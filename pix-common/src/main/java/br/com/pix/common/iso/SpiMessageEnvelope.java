package br.com.pix.common.iso;

import br.com.pix.common.spi.SpiChannel;

public record SpiMessageEnvelope(
        String messageType,
        String msgId,
        String endToEndId,
        SpiChannel channel,
        String rawXml
) {
}