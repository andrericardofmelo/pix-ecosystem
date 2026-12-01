package br.com.pix.qrcode.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class BrCodeService {

    public String staticQr(String key, String merchantName, String city) {
        return emv("01", key, merchantName, city, null, null);
    }

    public String dynamicQr(String key, String merchantName, String city, BigDecimal amount, String txid) {
        return emv("12", key, merchantName, city, amount, txid);
    }

    private String emv(String poiMethod, String key, String merchantName, String city,
                       BigDecimal amount, String txid) {
        String gui = tlv("00", "01", "br.gov.bcb.pix");
        String pixKey = tlv("01", formatLen(key), key);
        String merchantAccount = tlv("26", formatLen(gui + pixKey), gui + pixKey);
        String amt = amount == null ? "" : tlv("54", formatAmount(amount), formatAmount(amount));
        String tx = txid == null ? "" : tlv("62", formatLen(tlv("05", formatLen(txid), txid)), tlv("05", formatLen(txid), txid));
        String payload = tlv("00", "01", "01")
                + tlv("01", "02", poiMethod)
                + merchantAccount
                + tlv("52", "04", "0000")
                + tlv("53", "03", "986")
                + amt
                + tlv("58", "02", "BR")
                + tlv("59", formatLen(merchantName), merchantName)
                + tlv("60", formatLen(city), city)
                + tx;
        String crcPayload = payload + "6304";
        return crcPayload + crc16(crcPayload);
    }

    public String newTxId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 25);
    }

    private static String tlv(String id, String len, String value) {
        return id + len + value;
    }

    private static String formatLen(String value) {
        return String.format("%02d", value.length());
    }

    private static String formatAmount(BigDecimal amount) {
        return amount.setScale(2).toPlainString();
    }

    private static String crc16(String payload) {
        int polynom = 0x1021;
        int result = 0xFFFF;
        byte[] bytes = payload.getBytes();
        for (byte b : bytes) {
            result ^= (b & 0xFF) << 8;
            for (int i = 0; i < 8; i++) {
                if ((result & 0x8000) != 0) {
                    result = (result << 1) ^ polynom;
                } else {
                    result <<= 1;
                }
                result &= 0xFFFF;
            }
        }
        return String.format("%04X", result);
    }
}