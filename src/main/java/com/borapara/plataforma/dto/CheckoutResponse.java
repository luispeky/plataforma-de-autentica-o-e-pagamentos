package com.borapara.plataforma.dto;

/**
 * Resposta do checkout: para onde redirecionar o usuário a fim de concluir
 * o pagamento, mais a assinatura recém-criada (status PENDING).
 */
public record CheckoutResponse(
        String checkoutUrl,
        boolean sandbox,
        SubscriptionResponse subscription
) {
}
