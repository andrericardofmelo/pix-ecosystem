package br.com.pix.security;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(PixTlsProperties.class)
public class SecurityAutoConfiguration {
}