package com.borapara.plataforma.service.payment;

import com.borapara.plataforma.domain.Plan;
import com.borapara.plataforma.domain.User;
import com.borapara.plataforma.exception.BusinessException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.UUID;

/**
 * Integração com a API de assinaturas (preapproval) do Mercado Pago.
 *
 * Quando {@code app.mercadopago.access-token} está vazio, opera em modo
 * SIMULADO (sandbox): gera um id sintético e devolve uma URL de checkout local
 * que confirma o pagamento na hora — assim a plataforma roda de ponta a ponta
 * sem credenciais reais.
 *
 * Docs: https://www.mercadopago.com.br/developers/pt/reference/subscriptions/_preapproval/post
 */
@Component
public class MercadoPagoGateway implements PaymentGateway {

    private static final Logger log = LoggerFactory.getLogger(MercadoPagoGateway.class);
    private static final String API_BASE = "https://api.mercadopago.com";

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private final ObjectMapper objectMapper;
    private final String accessToken;
    private final String currency;
    private final String baseUrl;

    public MercadoPagoGateway(
            ObjectMapper objectMapper,
            @Value("${app.mercadopago.access-token:}") String accessToken,
            @Value("${app.mercadopago.currency:BRL}") String currency,
            @Value("${app.base-url:http://localhost:8081}") String baseUrl) {
        this.objectMapper = objectMapper;
        this.accessToken = accessToken == null ? "" : accessToken.trim();
        this.currency = currency;
        this.baseUrl = baseUrl;
    }

    @Override
    public boolean isSandbox() {
        return accessToken.isBlank();
    }

    @Override
    public PreapprovalResult createPreapproval(User user, Plan plan, String backUrl) {
        if (isSandbox()) {
            return simulate();
        }
        return callMercadoPago(user, plan, backUrl);
    }

    @Override
    public void cancel(String externalId) {
        if (isSandbox() || externalId == null) {
            return;
        }
        try {
            ObjectNode body = objectMapper.createObjectNode();
            body.put("status", "cancelled");

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API_BASE + "/preapproval/" + externalId))
                    .header("Authorization", "Bearer " + accessToken)
                    .header("Content-Type", "application/json")
                    .timeout(Duration.ofSeconds(15))
                    .method("PUT", HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 300) {
                log.warn("Falha ao cancelar preapproval {} no Mercado Pago: HTTP {} - {}",
                        externalId, response.statusCode(), response.body());
            }
        } catch (Exception ex) {
            log.warn("Erro ao cancelar preapproval {} no Mercado Pago", externalId, ex);
        }
    }

    // ---- modo simulado ---------------------------------------------------

    private PreapprovalResult simulate() {
        String externalId = "MOCK-" + UUID.randomUUID();
        // Página local que confirma o pagamento e ativa a assinatura na hora.
        String checkoutUrl = baseUrl + "/api/payments/simulate?ref=" + externalId;
        log.info("Mercado Pago em modo SIMULADO — checkout local gerado para {}", externalId);
        return new PreapprovalResult(externalId, checkoutUrl, true);
    }

    // ---- modo real -------------------------------------------------------

    private PreapprovalResult callMercadoPago(User user, Plan plan, String backUrl) {
        try {
            ObjectNode autoRecurring = objectMapper.createObjectNode();
            autoRecurring.put("frequency", plan.getBillingPeriod().getFrequency());
            autoRecurring.put("frequency_type", plan.getBillingPeriod().getFrequencyType());
            autoRecurring.put("transaction_amount", plan.getPriceCents() / 100.0);
            autoRecurring.put("currency_id", currency);

            ObjectNode body = objectMapper.createObjectNode();
            body.put("reason", "Assinatura " + plan.getName() + " — " + baseUrl);
            body.set("auto_recurring", autoRecurring);
            body.put("back_url", backUrl);
            body.put("payer_email", user.getEmail());
            body.put("status", "pending");

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API_BASE + "/preapproval"))
                    .header("Authorization", "Bearer " + accessToken)
                    .header("Content-Type", "application/json")
                    .timeout(Duration.ofSeconds(15))
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 300) {
                log.error("Mercado Pago recusou a criação da assinatura: HTTP {} - {}",
                        response.statusCode(), response.body());
                throw new BusinessException("Não foi possível iniciar o pagamento no Mercado Pago.");
            }

            JsonNode json = objectMapper.readTree(response.body());
            String externalId = json.path("id").asText();
            String checkoutUrl = json.path("init_point").asText(null);
            if (checkoutUrl == null || checkoutUrl.isBlank()) {
                checkoutUrl = json.path("sandbox_init_point").asText(backUrl);
            }
            return new PreapprovalResult(externalId, checkoutUrl, false);
        } catch (BusinessException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("Erro de comunicação com o Mercado Pago", ex);
            throw new BusinessException("Falha ao se comunicar com o provedor de pagamento.");
        }
    }
}
