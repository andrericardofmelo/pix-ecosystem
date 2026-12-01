package br.com.pix.common.kafka;

public final class PixTopics {

    public static final String PAYMENT_COMMANDS = "pix.payment.commands";
    public static final String PAYMENT_EVENTS = "pix.payment.events";
    public static final String SPI_INBOUND = "pix.spi.inbound";
    public static final String SPI_OUTBOUND = "pix.spi.outbound";
    public static final String DICT_EVENTS = "pix.dict.events";
    public static final String MED_COMMANDS = "pix.med.commands";
    public static final String MED_EVENTS = "pix.med.events";

    private PixTopics() {
    }
}