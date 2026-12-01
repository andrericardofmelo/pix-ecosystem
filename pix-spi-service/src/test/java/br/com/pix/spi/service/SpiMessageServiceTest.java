package br.com.pix.spi.service;

import br.com.pix.common.error.PixException;
import br.com.pix.common.kafka.PixTopics;
import br.com.pix.common.spi.PaymentPriority;
import br.com.pix.common.spi.SpiChannel;
import br.com.pix.observability.PixMetrics;
import br.com.pix.spi.client.BacenIcomClient;
import br.com.pix.spi.domain.SpiMessageDocument;
import br.com.pix.spi.repo.SpiMessageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SpiMessageServiceTest {

    @Mock
    private BacenIcomClient icomClient;
    @Mock
    private SpiMessageRepository repository;
    @Mock
    private KafkaTemplate<String, Object> kafkaTemplate;
    @Mock
    private PixMetrics metrics;

    private SpiMessageService service;

    @BeforeEach
    void setUp() {
        service = new SpiMessageService(icomClient, repository, kafkaTemplate, metrics);
    }

    @Test
    void sendPacs008WhenEndToEndUnique() {
        when(repository.findByEndToEndId("E2E1")).thenReturn(Optional.empty());
        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));

        service.sendPacs008("12345678", "M1", "E2E1", "11111111", "22222222",
                new BigDecimal("1.00"), PaymentPriority.PAGPRI);

        verify(icomClient).sendMessages(eq("12345678"), eq(SpiChannel.CPM), any(List.class));
        verify(kafkaTemplate).send(eq(PixTopics.SPI_OUTBOUND), any());
    }

    @Test
    void rejectsDuplicateEndToEndId() {
        when(repository.findByEndToEndId("E2E1")).thenReturn(Optional.of(new SpiMessageDocument()));

        assertThrows(PixException.class, () ->
                service.sendPacs008("12345678", "M1", "E2E1", "11111111", "22222222",
                        new BigDecimal("1"), PaymentPriority.PAGPRI));
    }
}