package br.com.pix.dict.domain;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Getter
@Setter
@Document("dict_keys")
public class DictKeyDocument {

    @Id
    private String id;
    @Indexed(unique = true)
    private String keyValue;
    private String keyType;
    private String accountNumber;
    private String branch;
    private String ispb;
    private String ownerName;
    private Instant updatedAt;
}