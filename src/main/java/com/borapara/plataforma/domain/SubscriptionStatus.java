package com.borapara.plataforma.domain;

/**
 * Ciclo de vida de uma assinatura.
 *
 * PENDING   : criada, aguardando confirmação do pagamento.
 * ACTIVE    : pagamento confirmado, acesso liberado.
 * CANCELLED : cancelada pelo usuário ou pela operadora.
 * EXPIRED   : período pago terminou sem renovação.
 */
public enum SubscriptionStatus {
    PENDING,
    ACTIVE,
    CANCELLED,
    EXPIRED
}
