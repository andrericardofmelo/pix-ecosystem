package br.com.pix.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "pix.tls")
public record PixTlsProperties(
        boolean enabled,
        String trustStorePath,
        String trustStorePassword,
        String keyStorePath,
        String keyStorePassword,
        int dnsTtlSeconds
) {
    public PixTlsProperties {
        if (dnsTtlSeconds <= 0) {
            dnsTtlSeconds = 60;
        }
    }
}