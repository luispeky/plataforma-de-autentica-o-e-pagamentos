package com.borapara.plataforma.service;

import com.borapara.plataforma.domain.BillingPeriod;
import com.borapara.plataforma.domain.Plan;
import com.borapara.plataforma.domain.Subscription;
import com.borapara.plataforma.domain.SubscriptionStatus;
import com.borapara.plataforma.domain.User;
import com.borapara.plataforma.dto.CheckoutResponse;
import com.borapara.plataforma.dto.SubscriptionResponse;
import com.borapara.plataforma.exception.BusinessException;
import com.borapara.plataforma.exception.ResourceNotFoundException;
import com.borapara.plataforma.repository.SubscriptionRepository;
import com.borapara.plataforma.service.payment.PaymentGateway;
import com.borapara.plataforma.service.payment.PreapprovalResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
public class SubscriptionService {

    private static final Logger log = LoggerFactory.getLogger(SubscriptionService.class);

    private final SubscriptionRepository subscriptionRepository;
    private final PlanService planService;
    private final PaymentGateway paymentGateway;
    private final String baseUrl;

    public SubscriptionService(SubscriptionRepository subscriptionRepository,
                               PlanService planService,
                               PaymentGateway paymentGateway,
                               @Value("${app.base-url:http://localhost:8081}") String baseUrl) {
        this.subscriptionRepository = subscriptionRepository;
        this.planService = planService;
        this.paymentGateway = paymentGateway;
        this.baseUrl = baseUrl;
    }

    /**
     * Inicia uma assinatura: cria o registro PENDING, dispara a preapproval no
     * provedor e devolve a URL de checkout para o usuário concluir o pagamento.
     */
    @Transactional
    public CheckoutResponse checkout(User user, Long planId) {
        Plan plan = planService.findById(planId);
        if (!plan.isActive()) {
            throw new BusinessException("Este plano não está disponível para assinatura.");
        }

        subscriptionRepository.findFirstByUserOrderByCreatedAtDesc(user).ifPresent(existing -> {
            if (existing.getStatus() == SubscriptionStatus.ACTIVE) {
                throw new BusinessException("Você já possui uma assinatura ativa.");
            }
        });

        Subscription subscription = new Subscription();
        subscription.setUser(user);
        subscription.setPlan(plan);
        subscription.setStatus(SubscriptionStatus.PENDING);
        subscription = subscriptionRepository.save(subscription);

        String backUrl = baseUrl + "/api/payments/return";
        PreapprovalResult result = paymentGateway.createPreapproval(user, plan, backUrl);

        subscription.setExternalId(result.externalId());
        subscription = subscriptionRepository.save(subscription);

        return new CheckoutResponse(result.checkoutUrl(), result.sandbox(),
                SubscriptionResponse.from(subscription));
    }

    @Transactional(readOnly = true)
    public List<Subscription> listByUser(User user) {
        return subscriptionRepository.findByUserWithPlan(user);
    }

    @Transactional(readOnly = true)
    public Subscription currentForUser(User user) {
        // A query traz plano/usuário via JOIN FETCH e já vem ordenada (mais recente primeiro).
        return subscriptionRepository.findByUserWithPlan(user).stream().findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Nenhuma assinatura encontrada para o usuário."));
    }

    /** Cancela a assinatura mais recente do usuário (e avisa o provedor). */
    @Transactional
    public Subscription cancelForUser(User user) {
        Subscription subscription = currentForUser(user);
        if (subscription.getStatus() == SubscriptionStatus.CANCELLED) {
            return subscription;
        }
        paymentGateway.cancel(subscription.getExternalId());
        subscription.setStatus(SubscriptionStatus.CANCELLED);
        return subscriptionRepository.save(subscription);
    }

    /**
     * Ativa a assinatura associada a um externalId. Chamado pelo webhook do
     * Mercado Pago (status authorized) e pela confirmação do modo simulado.
     */
    @Transactional
    public Subscription activateByExternalId(String externalId) {
        Subscription subscription = subscriptionRepository.findByExternalIdWithPlan(externalId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Assinatura não encontrada para o pagamento: " + externalId));

        subscription.setStatus(SubscriptionStatus.ACTIVE);
        subscription.setCurrentPeriodEnd(nextPeriodEnd(subscription.getPlan().getBillingPeriod()));
        log.info("Assinatura {} ativada (externalId={})", subscription.getId(), externalId);
        return subscriptionRepository.save(subscription);
    }

    /**
     * Aplica um status recebido do provedor (webhook). Mantém a lógica de
     * mapeamento em um só lugar.
     */
    @Transactional
    public void applyProviderStatus(String externalId, String providerStatus) {
        if (externalId == null || providerStatus == null) {
            return;
        }
        switch (providerStatus.toLowerCase()) {
            case "authorized", "approved", "active" -> activateByExternalId(externalId);
            case "cancelled", "canceled" -> subscriptionRepository.findByExternalIdWithPlan(externalId)
                    .ifPresent(s -> {
                        s.setStatus(SubscriptionStatus.CANCELLED);
                        subscriptionRepository.save(s);
                    });
            default -> log.info("Status '{}' do provedor ignorado para {}", providerStatus, externalId);
        }
    }

    private OffsetDateTime nextPeriodEnd(BillingPeriod period) {
        OffsetDateTime now = OffsetDateTime.now();
        return period == BillingPeriod.YEARLY ? now.plusYears(1) : now.plusMonths(1);
    }
}
