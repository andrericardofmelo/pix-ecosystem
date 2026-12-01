package br.com.pix.common.spi;

public final class SpiChannelRouter {

    private SpiChannelRouter() {
    }

    public static SpiChannel channelFor(PaymentPriority priority) {
        return priority == PaymentPriority.PAGAGD ? SpiChannel.CSM : SpiChannel.CPM;
    }

    public static SpiChannel channelForMessageType(String messageType) {
        if ("pacs.004".equalsIgnoreCase(messageType)) {
            return SpiChannel.CPM;
        }
        if ("pain.013".equalsIgnoreCase(messageType) || "pain.014".equalsIgnoreCase(messageType)
                || "camt.025".equalsIgnoreCase(messageType) || "trck.002".equalsIgnoreCase(messageType)) {
            return SpiChannel.CSM;
        }
        return SpiChannel.CPM;
    }
}