package br.com.pix.dict.web;

import br.com.pix.dict.client.DictClaimResponse;
import br.com.pix.dict.client.DictEntryResponse;
import br.com.pix.dict.client.RegisterKeyRequest;
import br.com.pix.dict.service.DictKeyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dict")
@RequiredArgsConstructor
public class DictController {

    private final DictKeyService dictKeyService;

    @GetMapping("/keys/{key}")
    public DictEntryResponse lookup(@PathVariable String key) {
        return dictKeyService.lookup(key);
    }

    @PutMapping("/keys/{key}")
    public DictEntryResponse register(@PathVariable String key, @Valid @RequestBody RegisterKeyRequest request) {
        return dictKeyService.register(key, request);
    }

    @PostMapping("/keys/{key}/claims")
    public DictClaimResponse claim(@PathVariable String key, @RequestParam String type) {
        return dictKeyService.openClaim(key, type);
    }
}