package br.com.pix.common.api;

/**
 * Resposta padrao para envio de mensagens SPI (pacs.008 / pacs.004).
 */
public record SpiSendResponse(String status, String endToEndId) {
}