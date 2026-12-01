package br.com.pix.dict.web;

import br.com.pix.dict.client.DictEntryResponse;
import br.com.pix.dict.client.RegisterKeyRequest;
import br.com.pix.dict.service.DictKeyService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/dict")
public class DictController {

    private final DictKeyService dictKeyService;

    public DictController(DictKeyService dictKeyService) {
        this.dictKeyService = dictKeyService;
    }

    @GetMapping("/keys/{key}")
    public DictEntryResponse lookup(@PathVariable String key) {
        return dictKeyService.lookup(key);
    }

    @PutMapping("/keys/{key}")
    public DictEntryResponse register(@PathVariable String key, @RequestBody RegisterKeyRequest request) {
        return dictKeyService.register(key, request);
    }

    @PostMapping("/keys/{key}/claims")
    public Map<String, String> claim(@PathVariable String key, @RequestParam String type) {
        return dictKeyService.openClaim(key, type);
    }
}