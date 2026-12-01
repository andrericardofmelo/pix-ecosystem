package br.com.pix.mock.icom.service;

import br.com.pix.common.ids.EndToEndIdGenerator;
import br.com.pix.common.iso.Iso20022MessageFactory;
import br.com.pix.common.spi.PaymentPriority;
import br.com.pix.common.spi.SpiChannel;
import br.com.pix.common.spi.SpiChannelRouter;
import br.com.pix.mock.icom.domain.SpiMessageStore;
import org.springframework.stereotype.Service;

@Service
public class SpiSettlementSimulator {

    private final SpiMessageStore store;

    public SpiSettlementSimulator(SpiMessageStore store) {
        this.store = store;
    }

    public String processInbound(String ispb, String rawXml) {
        String type = Iso20022MessageFactory.extractMessageType(rawXml);
        return switch (type.toLowerCase()) {
            case "pibr.001" -> {
                String echoId = extractBetween(rawXml, "<MsgId>", "</MsgId>");
                String response = Iso20022MessageFactory.pibr002(EndToEndIdGenerator.generate(ispb), echoId);
                store.addOutbound(ispb, response);
                yield "ACCEPTED";
            }
            case "pacs.008" -> settlePacs008(ispb, rawXml);
            case "pacs.004" -> settlePacs004(ispb, rawXml);
            default -> {
                if (rawXml.contains("FORCE_ADMI_ERROR")) {
                    yield "ADMI_QUEUED";
                }
                yield "ACCEPTED";
            }
        };
    }

    private String settlePacs008(String ispb, String rawXml) {
        String e2e = Iso20022MessageFactory.extractEndToEndId(rawXml);
        SpiChannel channel = resolveChannel(rawXml);
        if (channel == SpiChannel.CSM && rawXml.contains("FORCE_CPM_ONLY")) {
            return "REJECTED_CHANNEL";
        }
        String msgId = EndToEndIdGenerator.generate(ispb);
        String pacs002 = Iso20022MessageFactory.pacs002Accepted(msgId, e2e, channel);
        store.addOutbound(ispb, pacs002);

        String creditorIspb = extractBetween(rawXml, "<CdtrAgt>", "</CdtrAgt>");
        if (creditorIspb != null) {
            String forward = rawXml.replace(debtorTag(rawXml), "");
            store.addOutbound(extractCreditorIspb(rawXml), forward);
        }
        return "ACCEPTED";
    }

    private String settlePacs004(String ispb, String rawXml) {
        String original = extractBetween(rawXml, "<OrgnlEndToEndId>", "</OrgnlEndToEndId>");
        String msgId = EndToEndIdGenerator.generate(ispb);
        store.addOutbound(ispb, Iso20022MessageFactory.pacs002Accepted(msgId, original, SpiChannel.CPM));
        return "ACCEPTED";
    }

    private SpiChannel resolveChannel(String rawXml) {
        if (rawXml.contains("PAGAGD")) {
            return SpiChannelRouter.channelFor(PaymentPriority.PAGAGD);
        }
        return SpiChannel.CPM;
    }

    private static String extractBetween(String xml, String open, String close) {
        int start = xml.indexOf(open);
        if (start < 0) {
            return null;
        }
        start += open.length();
        int end = xml.indexOf(close, start);
        return end > start ? xml.substring(start, end) : null;
    }

    private static String debtorTag(String xml) {
        return extractBetween(xml, "<DbtrAgt>", "</DbtrAgt>");
    }

    private static String extractCreditorIspb(String xml) {
        String block = extractBetween(xml, "<CdtrAgt>", "</CdtrAgt>");
        if (block == null) {
            return "00000000";
        }
        String id = extractBetween(block, "<Id>", "</Id>");
        return id != null ? id : "00000000";
    }
}