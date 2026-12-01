package br.com.pix.spi.client;

import br.com.pix.common.spi.SpiChannel;

import java.util.List;

public interface BacenIcomClient {

    void sendMessages(String ispb, SpiChannel channel, List<String> rawXmlMessages);

    List<InboundMessage> pollOutbound(String ispb);
}