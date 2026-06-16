package com.borapara.plataforma.dto;

import jakarta.validation.constraints.NotNull;

/** Pedido de início de assinatura para um plano. */
public class CheckoutRequest {

    @NotNull(message = "O id do plano é obrigatório.")
    private Long planId;

    public Long getPlanId() {
        return planId;
    }

    public void setPlanId(Long planId) {
        this.planId = planId;
    }
}
