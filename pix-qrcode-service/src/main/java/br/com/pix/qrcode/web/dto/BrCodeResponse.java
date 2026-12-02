package br.com.pix.qrcode.web.dto;

public record BrCodeResponse(String brcode, String txid) {
    public static BrCodeResponse staticOnly(String brcode) {
        return new BrCodeResponse(brcode, null);
    }

    public static BrCodeResponse dynamic(String brcode, String txid) {
        return new BrCodeResponse(brcode, txid);
    }
}