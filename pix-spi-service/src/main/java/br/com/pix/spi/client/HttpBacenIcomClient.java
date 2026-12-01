package br.com.pix.spi.client;

import br.com.pix.common.spi.SpiChannel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Component
public class HttpBacenIcomClient implements BacenIcomClient {

    private final RestClient cpmClient;
    private final RestClient csmClient;
    private final String outBaseUrl;

    public HttpBacenIcomClient(
            @Value("${pix.bacen.icom.cpm-url:http://localhost:16422}") String cpmUrl,
            @Value("${pix.bacen.icom.csm-url:http://localhost:16422}") String csmUrl,
            @Value("${pix.bacen.icom.cpm-url:http://localhost:16422}") String outBaseUrl) {
        this.cpmClient = RestClient.builder().baseUrl(cpmUrl).build();
        this.csmClient = RestClient.builder().baseUrl(csmUrl).build();
        this.outBaseUrl = outBaseUrl;
    }

    @Override
    public void sendMessages(String ispb, SpiChannel channel, List<String> rawXmlMessages) {
        String payload = String.join("", rawXmlMessages);
        RestClient client = channel == SpiChannel.CSM ? csmClient : cpmClient;
        client.post()
                .uri("/api/v1/in/{ispb}/msgs", ispb)
                .contentType(MediaType.APPLICATION_XML)
                .body(payload)
                .retrieve()
                .body(Map.class);
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<InboundMessage> pollOutbound(String ispb) {
        List<Map<String, Object>> body = RestClient.create(outBaseUrl)
                .get()
                .uri("/api/v1/out/{ispb}/msgs", ispb)
                .retrieve()
                .body(List.class);
        if (body == null) {
            return List.of();
        }
        return body.stream()
                .map(m -> new InboundMessage(String.valueOf(m.get("rawXml"))))
                .toList();
    }
}