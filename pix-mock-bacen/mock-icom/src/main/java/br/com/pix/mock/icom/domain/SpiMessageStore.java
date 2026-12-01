package br.com.pix.mock.icom.domain;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class SpiMessageStore {

    private final Map<String, List<StoredMessage>> inboundByIspb = new ConcurrentHashMap<>();
    private final Map<String, List<StoredMessage>> outboundByIspb = new ConcurrentHashMap<>();
    private final Map<String, StoredMessage> byMsgId = new ConcurrentHashMap<>();

    public void addInbound(String ispb, String rawXml) {
        StoredMessage msg = new StoredMessage(rawXml, Instant.now());
        inboundByIspb.computeIfAbsent(ispb, k -> new ArrayList<>()).add(msg);
    }

    public void addOutbound(String ispb, String rawXml) {
        StoredMessage msg = new StoredMessage(rawXml, Instant.now());
        outboundByIspb.computeIfAbsent(ispb, k -> new ArrayList<>()).add(msg);
    }

    public List<StoredMessage> pollOutbound(String ispb) {
        List<StoredMessage> queue = outboundByIspb.getOrDefault(ispb, List.of());
        outboundByIspb.put(ispb, new ArrayList<>());
        return queue;
    }

    public record StoredMessage(String rawXml, Instant receivedAt) {
    }
}