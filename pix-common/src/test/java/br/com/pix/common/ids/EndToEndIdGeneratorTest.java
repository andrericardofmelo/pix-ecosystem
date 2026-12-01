package br.com.pix.common.ids;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EndToEndIdGeneratorTest {

    @Test
    void generates32CharsStartingWithE() {
        String id = EndToEndIdGenerator.generate("12345678");
        assertEquals(32, id.length());
        assertTrue(id.startsWith("E"));
    }
}