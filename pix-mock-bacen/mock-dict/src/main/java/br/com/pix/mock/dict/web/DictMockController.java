package br.com.pix.mock.dict.web;

import br.com.pix.common.ids.PixKeyValidator;
import br.com.pix.mock.dict.domain.DictKeyEntry;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/v2")
public class DictMockController {

    private final Map<String, DictKeyEntry> keys = new ConcurrentHashMap<>();
    private final Map<String, String> claims = new ConcurrentHashMap<>();
    private volatile boolean partialOutage;

    @GetMapping("/entries/{key}")
    public DictKeyEntry lookup(@PathVariable String key) {
        if (partialOutage) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Simulacao indisponibilidade DICT");
        }
        DictKeyEntry entry = keys.get(key);
        if (entry == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Chave nao encontrada");
        }
        return entry;
    }

    @PutMapping("/entries/{key}")
    public DictKeyEntry register(@PathVariable String key, @RequestBody RegisterRequest request) {
        PixKeyValidator.KeyType type = PixKeyValidator.detect(key);
        DictKeyEntry entry = new DictKeyEntry(
                key,
                type.name(),
                request.accountNumber(),
                request.branch(),
                request.ispb(),
                request.ownerName(),
                request.ownerTaxId(),
                Instant.now(),
                null
        );
        keys.put(key, entry);
        return entry;
    }

    @DeleteMapping("/entries/{key}")
    public ResponseEntity<Void> delete(@PathVariable String key) {
        keys.remove(key);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/claims")
    public Map<String, String> openClaim(@RequestBody ClaimRequest request) {
        String claimId = UUID.randomUUID().toString();
        claims.put(claimId, request.key() + ":" + request.type());
        return Map.of("claimId", claimId, "status", "OPEN");
    }

    @PostMapping("/admin/outage")
    public void setOutage(@RequestParam boolean enabled) {
        partialOutage = enabled;
    }

    public record RegisterRequest(
            String accountNumber,
            String branch,
            String ispb,
            String ownerName,
            String ownerTaxId
    ) {
    }

    public record ClaimRequest(String key, String type) {
    }
}