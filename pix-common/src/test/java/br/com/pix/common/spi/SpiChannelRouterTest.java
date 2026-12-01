package br.com.pix.common.spi;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SpiChannelRouterTest {

    @Test
    void pagagdUsesCsm() {
        assertEquals(SpiChannel.CSM, SpiChannelRouter.channelFor(PaymentPriority.PAGAGD));
    }

    @Test
    void pacs004AlwaysCpm() {
        assertEquals(SpiChannel.CPM, SpiChannelRouter.channelForMessageType("pacs.004"));
    }
}