package br.com.pix.orchestrator.domain;

public enum PaymentStatus {
    INITIATED,
    DICT_RESOLVED,
    DEBITED,
    SENT_TO_SPI,
    SETTLED,
    REJECTED
}