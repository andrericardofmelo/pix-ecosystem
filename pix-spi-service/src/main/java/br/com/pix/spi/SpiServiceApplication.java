package br.com.pix.spi;

import br.com.pix.security.SecurityAutoConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@Import(SecurityAutoConfiguration.class)
public class SpiServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpiServiceApplication.class, args);
    }
}