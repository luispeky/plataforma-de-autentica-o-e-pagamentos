package com.borapara.plataforma.dto;

import com.borapara.plataforma.domain.BillingPeriod;
import com.borapara.plataforma.domain.Plan;

/** Representação de saída de um plano. */
public record PlanResponse(
        Long id,
        String name,
        String slug,
        String description,
        int priceCents,
        BillingPeriod billingPeriod,
        boolean active
) {

    public static PlanResponse from(Plan plan) {
        return new PlanResponse(
                plan.getId(),
                plan.getName(),
                plan.getSlug(),
                plan.getDescription(),
                plan.getPriceCents(),
                plan.getBillingPeriod(),
                plan.isActive());
    }
}
