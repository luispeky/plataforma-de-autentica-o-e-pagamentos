package com.borapara.plataforma.dto;

import com.borapara.plataforma.domain.Subscription;
import com.borapara.plataforma.domain.SubscriptionStatus;

import java.time.OffsetDateTime;

/** Representação de saída de uma assinatura. */
public record SubscriptionResponse(
        Long id,
        SubscriptionStatus status,
        PlanResponse plan,
        String externalId,
        OffsetDateTime currentPeriodEnd,
        OffsetDateTime createdAt
) {

    public static SubscriptionResponse from(Subscription subscription) {
        return new SubscriptionResponse(
                subscription.getId(),
                subscription.getStatus(),
                PlanResponse.from(subscription.getPlan()),
                subscription.getExternalId(),
                subscription.getCurrentPeriodEnd(),
                subscription.getCreatedAt());
    }
}
