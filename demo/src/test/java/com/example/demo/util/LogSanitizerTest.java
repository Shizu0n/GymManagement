package com.example.demo.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class LogSanitizerTest {

    @Test
    void mascaraCpfFormatadoESoNumeros() {
        assertEquals("CPF ***.***.***-** inválido", LogSanitizer.sanitize("CPF 123.456.789-09 inválido"));
        assertEquals("CPF ***.***.***-** inválido", LogSanitizer.sanitize("CPF 12345678909 inválido"));
    }

    @Test
    void mascaraEmail() {
        assertEquals("Contato j***@gmail.com", LogSanitizer.sanitize("Contato joao.silva@gmail.com"));
    }

    @Test
    void mascaraCredenciaisEmUrlEPares() {
        assertEquals("jdbc:mysql://root:***@localhost:3306/gym",
                LogSanitizer.sanitize("jdbc:mysql://root:s3cr3t@localhost:3306/gym"));
        assertEquals("jdbc:mysql://localhost/gym?user=root&password=***",
                LogSanitizer.sanitize("jdbc:mysql://localhost/gym?user=root&password=s3cr3t"));
        assertEquals("Authorization: ***", LogSanitizer.sanitize("Authorization: Bearer abc.def.ghi"));
    }

    @Test
    void preservaTextoComumEIds() {
        assertEquals("Aluno 42 matriculado no plano 7", LogSanitizer.sanitize("Aluno 42 matriculado no plano 7"));
        assertNull(LogSanitizer.sanitize((String) null));
    }
}
