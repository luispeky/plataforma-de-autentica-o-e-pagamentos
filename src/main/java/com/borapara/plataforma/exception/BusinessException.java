package com.borapara.plataforma.exception;

/**
 * Erro de regra de negócio (ex: e-mail já cadastrado, assinatura já ativa).
 * Mapeado para HTTP 409/400 no handler global.
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
