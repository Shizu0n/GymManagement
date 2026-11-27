package com.example.demo.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Confere que os filtros e o mascaramento de log estão de fato ligados na aplicação
 * (não só que as classes funcionam isoladamente).
 */
@SpringBootTest(properties = "app.rate-limit.requests-per-minute=2")
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class SecurityWiringIntegrationTest {

    private static final Logger log = LoggerFactory.getLogger(SecurityWiringIntegrationTest.class);

    @Autowired
    private MockMvc mockMvc;

    @Test
    void apiAplicaHeadersDeSegurancaERateLimit() throws Exception {
        mockMvc.perform(get("/api/alunos").with(r -> { r.setRemoteAddr("203.0.113.7"); return r; }))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("X-Frame-Options", "DENY"))
                .andExpect(header().string("Content-Security-Policy", "default-src 'none'; frame-ancestors 'none'"))
                .andExpect(header().string("RateLimit-Limit", "2"));

        mockMvc.perform(get("/api/alunos").with(r -> { r.setRemoteAddr("203.0.113.7"); return r; }))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/alunos").with(r -> { r.setRemoteAddr("203.0.113.7"); return r; }))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists("Retry-After"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"));
    }

    @Test
    void logMascaraCpfEmailESenhaInclusiveEmStackTrace(CapturedOutput output) {
        log.warn("Aluno com CPF 123.456.789-09 e e-mail maria@academia.com, senha=abc123");
        log.error("Falha ao salvar", new IllegalStateException("Duplicate entry '98765432100' for key 'cpf'"));

        assertThat(output.getOut())
                .contains("***.***.***-**")
                .contains("m***@academia.com")
                .contains("senha=***")
                .doesNotContain("123.456.789-09")
                .doesNotContain("maria@academia.com")
                .doesNotContain("abc123")
                .doesNotContain("98765432100");
    }
}
