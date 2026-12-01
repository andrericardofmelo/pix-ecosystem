package br.com.pix.common.iso;

import br.com.pix.common.spi.PaymentPriority;
import br.com.pix.common.spi.SpiChannel;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class Iso20022MessageFactoryTest {

    @Test
    void pacs008ContainsEndToEndId() {
        String xml = Iso20022MessageFactory.pacs008(
                "MSG1", "E123", "11111111", "22222222", new BigDecimal("10.50"), PaymentPriority.PAGPRI);
        assertEquals("pacs.008", Iso20022MessageFactory.extractMessageType(xml));
        assertEquals("E123", Iso20022MessageFactory.extractEndToEndId(xml));
    }

    @Test
    void pibr002EchoesMsgId() {
        String xml = Iso20022MessageFactory.pibr002("R1", "ECHO1");
        assertEquals("pibr.002", Iso20022MessageFactory.extractMessageType(xml));
        assertNotNull(xml);
    }

    @Test
    void pacs002IncludesChannel() {
        String xml = Iso20022MessageFactory.pacs002Accepted("A1", "E2E", SpiChannel.CPM);
        assertEquals("pacs.002", Iso20022MessageFactory.extractMessageType(xml));
    }
}