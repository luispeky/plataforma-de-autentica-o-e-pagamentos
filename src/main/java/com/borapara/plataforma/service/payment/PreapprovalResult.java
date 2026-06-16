package com.borapara.plataforma.service.payment;

/**
 * Resultado da criação de uma assinatura recorrente no provedor.
 *
 * @param externalId  id da preapproval no provedor (ou id sintético no mock)
 * @param checkoutUrl URL para onde redirecionar o usuário e concluir o pagamento
 * @param sandbox     true quando rodando em modo simulado/teste
 */
public record PreapprovalResult(String externalId, String checkoutUrl, boolean sandbox) {
}
