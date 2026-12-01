package br.com.pix.mock.icom.web;

import br.com.pix.mock.icom.domain.SpiMessageStore;
import br.com.pix.mock.icom.service.SpiSettlementSimulator;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class IcomController {

    private final SpiMessageStore store;
    private final SpiSettlementSimulator settlement;

    public IcomController(SpiMessageStore store, SpiSettlementSimulator settlement) {
        this.store = store;
        this.settlement = settlement;
    }

    @PostMapping(value = "/in/{ispb}/msgs", consumes = {MediaType.APPLICATION_XML_VALUE, MediaType.TEXT_PLAIN_VALUE})
    public ResponseEntity<Map<String, Object>> inbound(@PathVariable String ispb, @RequestBody String body) {
        String[] messages = body.contains("</Envelope>") ? body.split("(?<=</Envelope>)") : new String[]{body};
        int accepted = 0;
        for (String msg : messages) {
            if (msg.isBlank()) {
                continue;
            }
            store.addInbound(ispb, msg.trim());
            String status = settlement.processInbound(ispb, msg.trim());
            if ("ACCEPTED".equals(status) || "ADMI_QUEUED".equals(status)) {
                accepted++;
            }
        }
        return ResponseEntity.accepted().body(Map.of("accepted", accepted, "ispb", ispb));
    }

    @GetMapping("/out/{ispb}/msgs")
    public ResponseEntity<List<SpiMessageStore.StoredMessage>> outbound(@PathVariable String ispb) {
        return ResponseEntity.ok(store.pollOutbound(ispb));
    }

    @PostMapping("/admin/scenario/{ispb}")
    public ResponseEntity<Void> setScenario(@PathVariable String ispb, @RequestParam String scenario) {
        store.addInbound(ispb, "<!-- scenario:" + scenario + " -->");
        return ResponseEntity.ok().build();
    }
}