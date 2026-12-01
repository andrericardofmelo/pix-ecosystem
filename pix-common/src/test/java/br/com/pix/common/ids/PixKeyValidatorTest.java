package br.com.pix.common.ids;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PixKeyValidatorTest {

    @Test
    void detectsCpf() {
        assertEquals(PixKeyValidator.KeyType.CPF, PixKeyValidator.detect("12345678901"));
    }

    @Test
    void detectsEmail() {
        assertEquals(PixKeyValidator.KeyType.EMAIL, PixKeyValidator.detect("user@bank.com.br"));
    }

    @Test
    void rejectsInvalidKey() {
        assertThrows(IllegalArgumentException.class, () -> PixKeyValidator.detect("not-a-key"));
    }
}