package com.borapara.plataforma.domain;

/**
 * Periodicidade de cobrança de um plano.
 * Mapeia diretamente para o auto_recurring do Mercado Pago
 * (frequency + frequency_type).
 */
public enum BillingPeriod {

    MONTHLY(1, "months"),
    YEARLY(1, "years");

    private final int frequency;
    private final String frequencyType;

    BillingPeriod(int frequency, String frequencyType) {
        this.frequency = frequency;
        this.frequencyType = frequencyType;
    }

    public int getFrequency() {
        return frequency;
    }

    public String getFrequencyType() {
        return frequencyType;
    }
}
