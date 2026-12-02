package br.com.pix.spi.domain;

import br.com.pix.common.spi.SpiChannel;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Getter
@Setter
@Document("spi_messages")
public class SpiMessageDocument {

    @Id
    private String id;
    @Indexed(unique = true, sparse = true)
    private String endToEndId;
    private String msgId;
    private String messageType;
    private SpiChannel channel;
    private String direction;
    private String rawXml;
    private Instant createdAt;
}