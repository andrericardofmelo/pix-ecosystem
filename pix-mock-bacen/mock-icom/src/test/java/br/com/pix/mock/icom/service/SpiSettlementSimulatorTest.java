package br.com.pix.mock.icom.service;

import br.com.pix.common.iso.Iso20022MessageFactory;
import br.com.pix.common.spi.PaymentPriority;
import br.com.pix.mock.icom.domain.SpiMessageStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SpiSettlementSimulatorTest {

    private SpiMessageStore store;
    private SpiSettlementSimulator simulator;

    @BeforeEach
    void setUp() {
        store = new SpiMessageStore();
        simulator = new SpiSettlementSimulator(store);
    }

    @Test
    void pibr001ReturnsPibr002Outbound() {
        String pibr = Iso20022MessageFactory.pibr001("ECHO123");
        String status = simulator.processInbound("12345678", pibr);

        assertEquals("ACCEPTED", status);
        List<SpiMessageStore.StoredMessage> out = store.pollOutbound("12345678");
        assertEquals(1, out.size());
        assertEquals("pibr.002", Iso20022MessageFactory.extractMessageType(out.getFirst().rawXml()));
    }

    @Test
    void pacs008GeneratesPacs002() {
        String pacs008 = Iso20022MessageFactory.pacs008(
                "M1", "E2E123", "11111111", "22222222", new BigDecimal("10"), PaymentPriority.PAGPRI);
        String status = simulator.processInbound("12345678", pacs008);

        assertEquals("ACCEPTED", status);
        List<SpiMessageStore.StoredMessage> out = store.pollOutbound("12345678");
        assertEquals(1, out.size());
        assertEquals("pacs.002", Iso20022MessageFactory.extractMessageType(out.getFirst().rawXml()));
    }
}