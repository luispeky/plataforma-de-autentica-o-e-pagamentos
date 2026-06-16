package com.borapara.plataforma.service.payment;

import com.borapara.plataforma.domain.Plan;
import com.borapara.plataforma.domain.User;

/**
 * Abstração sobre o provedor de pagamentos (Mercado Pago).
 * Permite trocar o provedor — ou usar o modo simulado — sem mexer no serviço.
 */
public interface PaymentGateway {

    /** Cria uma assinatura recorrente (preapproval) e devolve a URL de checkout. */
    PreapprovalResult createPreapproval(User user, Plan plan, String backUrl);

    /** Cancela a assinatura recorrente no provedor (best-effort). */
    void cancel(String externalId);

    /** true quando o provedor está em modo simulado (sem credenciais reais). */
    boolean isSandbox();
}
