package br.com.pix.qrcode.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BrCodeServiceTest {

    private BrCodeService service;

    @BeforeEach
    void setUp() {
        service = new BrCodeService();
    }

    @Test
    void staticQrContainsPixKeyAndCrc() {
        String brcode = service.staticQr("user@bank.com", "Loja", "SP");
        assertTrue(brcode.startsWith("000201"));
        assertTrue(brcode.contains("user@bank.com"));
        assertTrue(brcode.matches(".*6304[0-9A-F]{4}$"));
    }

    @Test
    void dynamicQrIncludesAmount() {
        String brcode = service.dynamicQr("user@bank.com", "Loja", "SP", new BigDecimal("99.90"), "tx123");
        assertTrue(brcode.contains("99.90"));
    }

    @Test
    void newTxIdMax25Chars() {
        String txid = service.newTxId();
        assertEquals(25, txid.length());
    }
}