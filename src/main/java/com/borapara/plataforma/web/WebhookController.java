package com.borapara.plataforma.web;

import com.borapara.plataforma.service.SubscriptionService;
import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Recebe as notificações (webhooks) do Mercado Pago.
 *
 * Para assinaturas, o evento de interesse é "preapproval". A notificação traz
 * o id da preapproval; aqui ela é casada com a assinatura e ativada. Sempre
 * responde 200 para o provedor não reenviar indefinidamente.
 */
@RestController
@RequestMapping("/api/webhooks")
public class WebhookController {

    private static final Logger log = LoggerFactory.getLogger(WebhookController.class);

    private final SubscriptionService subscriptionService;

    public WebhookController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @PostMapping("/mercadopago")
    public ResponseEntity<Void> mercadoPago(
            @RequestParam(required = false) String type,
            @RequestParam(name = "data.id", required = false) String dataId,
            @RequestBody(required = false) JsonNode body) {

        try {
            String eventType = type != null ? type
                    : (body != null ? body.path("type").asText(null) : null);

            String externalId = dataId;
            if (externalId == null && body != null) {
                externalId = body.path("data").path("id").asText(null);
                if (externalId == null || externalId.isBlank()) {
                    externalId = body.path("id").asText(null);
                }
            }

            log.info("Webhook Mercado Pago recebido: type={} externalId={}", eventType, externalId);

            if (externalId != null && !externalId.isBlank()) {
                String status = body != null ? body.path("data").path("status").asText("authorized") : "authorized";
                subscriptionService.applyProviderStatus(externalId, status);
            }
        } catch (Exception ex) {
            // Não propaga erro: responde 200 para evitar reenvio em loop.
            log.warn("Erro ao processar webhook do Mercado Pago", ex);
        }

        return ResponseEntity.ok().build();
    }
}
