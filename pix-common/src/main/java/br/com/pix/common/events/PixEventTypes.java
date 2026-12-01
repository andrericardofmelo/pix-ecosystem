package br.com.pix.common.events;

public final class PixEventTypes {

    public static final String PAYMENT_INITIATED = "PaymentInitiated";
    public static final String PAYMENT_SETTLED = "PaymentSettled";
    public static final String PAYMENT_REJECTED = "PaymentRejected";
    public static final String REFUND_REQUESTED = "RefundRequested";
    public static final String REFUND_SETTLED = "RefundSettled";
    public static final String DICT_KEY_REGISTERED = "DictKeyRegistered";
    public static final String MED_OPENED = "MedOpened";
    public static final String SPI_INBOUND = "SpiInbound";

    private PixEventTypes() {
    }
}