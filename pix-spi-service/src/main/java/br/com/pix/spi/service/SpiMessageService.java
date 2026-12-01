package br.com.pix.spi.service;

import br.com.pix.common.error.PixErrorCode;
import br.com.pix.common.error.PixException;
import br.com.pix.common.events.PixEventTypes;
import br.com.pix.common.iso.Iso20022MessageFactory;
import br.com.pix.common.kafka.PixTopics;
import br.com.pix.common.spi.PaymentPriority;
import br.com.pix.common.spi.SpiChannel;
import br.com.pix.common.spi.SpiChannelRouter;
import br.com.pix.observability.PixMetrics;
import br.com.pix.spi.client.BacenIcomClient;
import br.com.pix.spi.client.InboundMessage;
import br.com.pix.spi.domain.SpiMessageDocument;
import br.com.pix.spi.repo.SpiMessageRepository;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
public class SpiMessageService {

    private final BacenIcomClient icomClient;
    private final SpiMessageRepository repository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final PixMetrics metrics;

    public SpiMessageService(BacenIcomClient icomClient, SpiMessageRepository repository,
                             KafkaTemplate<String, Object> kafkaTemplate, PixMetrics metrics) {
        this.icomClient = icomClient;
        this.repository = repository;
        this.kafkaTemplate = kafkaTemplate;
        this.metrics = metrics;
    }

    public void sendPacs008(String ispb, String msgId, String endToEndId, String debtorIspb, String creditorIspb,
                            BigDecimal amount, PaymentPriority priority) {
        SpiChannel channel = SpiChannelRouter.channelFor(priority);
        ensureEndToEndUnique(endToEndId);
        String xml = Iso20022MessageFactory.pacs008(msgId, endToEndId, debtorIspb, creditorIspb, amount, priority);
        persist("OUT", xml, channel, endToEndId, msgId);
        try {
            icomClient.sendMessages(ispb, channel, List.of(xml));
        } catch (Exception e) {
            metrics.icomOutboundError();
            throw new PixException(PixErrorCode.INTERNAL_ERROR, "Falha no envio ICOM");
        }
        kafkaTemplate.send(PixTopics.SPI_OUTBOUND, Map.of("endToEndId", endToEndId, "channel", channel.name()));
    }

    public void sendPacs004Refund(String ispb, String msgId, String endToEndId, String originalEndToEndId, BigDecimal amount) {
        SpiChannel channel = SpiChannelRouter.channelForMessageType("pacs.004");
        String xml = Iso20022MessageFactory.pacs004Refund(msgId, endToEndId, originalEndToEndId, amount);
        persist("OUT", xml, channel, endToEndId, msgId);
        icomClient.sendMessages(ispb, channel, List.of(xml));
    }

    public void connectivityTest(String ispb, String msgId, SpiChannel channel) {
        String xml = Iso20022MessageFactory.pibr001(msgId);
        persist("OUT", xml, channel, null, msgId);
        icomClient.sendMessages(ispb, channel, List.of(xml));
    }

    @Scheduled(fixedDelayString = "${pix.spi.poll-interval-ms:2000}")
    public void pollInbound() {
        String ispb = "12345678";
        List<InboundMessage> messages = icomClient.pollOutbound(ispb);
        for (InboundMessage message : messages) {
            String type = Iso20022MessageFactory.extractMessageType(message.rawXml());
            String e2e = Iso20022MessageFactory.extractEndToEndId(message.rawXml());
            SpiChannel channel = SpiChannelRouter.channelForMessageType(type);
            persist("IN", message.rawXml(), channel, e2e, null);
            kafkaTemplate.send(PixTopics.SPI_INBOUND, Map.of(
                    "type", PixEventTypes.SPI_INBOUND,
                    "messageType", type,
                    "endToEndId", e2e == null ? "" : e2e,
                    "rawXml", message.rawXml()
            ));
        }
    }

    private void ensureEndToEndUnique(String endToEndId) {
        if (repository.findByEndToEndId(endToEndId).isPresent()) {
            throw new PixException(PixErrorCode.IDEMPOTENCY_CONFLICT, "EndToEndId duplicado");
        }
    }

    private void persist(String direction, String xml, SpiChannel channel, String endToEndId, String msgId) {
        SpiMessageDocument doc = new SpiMessageDocument();
        doc.setDirection(direction);
        doc.setRawXml(xml);
        doc.setChannel(channel);
        doc.setEndToEndId(endToEndId);
        doc.setMsgId(msgId);
        doc.setMessageType(Iso20022MessageFactory.extractMessageType(xml));
        doc.setCreatedAt(Instant.now());
        repository.save(doc);
    }
}