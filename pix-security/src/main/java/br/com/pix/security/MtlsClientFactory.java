package br.com.pix.security;

import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.client5.http.ssl.DefaultClientTlsStrategy;
import org.apache.hc.core5.util.Timeout;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.net.ssl.SSLContext;
import java.util.concurrent.TimeUnit;

@Component
public class MtlsClientFactory {

    private final PixTlsProperties properties;

    public MtlsClientFactory(PixTlsProperties properties) {
        this.properties = properties;
    }

    public CloseableHttpClient createClient(Timeout responseTimeout) {
        RequestConfig config = RequestConfig.custom()
                .setResponseTimeout(responseTimeout)
                .setConnectionRequestTimeout(Timeout.of(5, TimeUnit.SECONDS))
                .build();

        if (!properties.enabled()) {
            return HttpClients.custom()
                    .setDefaultRequestConfig(config)
                    .build();
        }

        try {
            SSLContext sslContext = SelfSignedDevSslContext.buildDevContext();
            var tlsStrategy = new DefaultClientTlsStrategy(sslContext, (hostname, session) -> true);
            var cm = PoolingHttpClientConnectionManagerBuilder.create()
                    .setTlsSocketStrategy(tlsStrategy)
                    .setMaxConnPerRoute(50)
                    .setMaxConnTotal(200)
                    .build();
            return HttpClients.custom()
                    .setConnectionManager(cm)
                    .setDefaultRequestConfig(config)
                    .build();
        } catch (Exception e) {
            throw new IllegalStateException("Falha ao configurar mTLS", e);
        }
    }
}