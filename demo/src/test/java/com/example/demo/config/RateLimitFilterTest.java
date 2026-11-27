package com.example.demo.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class RateLimitFilterTest {

    /** Relógio controlável para avançar a janela sem esperar 1 minuto. */
    private static final class MutableClock extends Clock {
        private Instant now;

        MutableClock(Instant start) {
            this.now = start;
        }

        void advanceSeconds(long seconds) {
            now = now.plusSeconds(seconds);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }

    private MockHttpServletResponse call(RateLimitFilter filter, String ip) throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/alunos");
        request.setRemoteAddr(ip);
        MockHttpServletResponse response = new MockHttpServletResponse();
        filter.doFilter(request, response, new MockFilterChain());
        return response;
    }

    @Test
    void bloqueiaComStatus429QuandoPassaDoLimiteDaJanela() throws Exception {
        MutableClock clock = new MutableClock(Instant.parse("2026-01-01T10:00:05Z"));
        RateLimitFilter filter = new RateLimitFilter(3, true, clock);

        for (int i = 1; i <= 3; i++) {
            MockHttpServletResponse ok = call(filter, "10.0.0.1");
            assertEquals(200, ok.getStatus(), "requisição " + i + " deveria passar");
            assertEquals(String.valueOf(3 - i), ok.getHeader("RateLimit-Remaining"));
        }

        MockHttpServletResponse blocked = call(filter, "10.0.0.1");
        assertEquals(429, blocked.getStatus());
        assertEquals("55", blocked.getHeader("Retry-After"));
        assertTrue(blocked.getContentAsString().contains("\"status\":429"));
    }

    @Test
    void contaCadaIpSeparadamente() throws Exception {
        RateLimitFilter filter = new RateLimitFilter(1, true, new MutableClock(Instant.parse("2026-01-01T10:00:00Z")));

        assertEquals(200, call(filter, "10.0.0.1").getStatus());
        assertEquals(429, call(filter, "10.0.0.1").getStatus());
        assertEquals(200, call(filter, "10.0.0.2").getStatus());
    }

    @Test
    void liberaNovamenteNaJanelaSeguinte() throws Exception {
        MutableClock clock = new MutableClock(Instant.parse("2026-01-01T10:00:30Z"));
        RateLimitFilter filter = new RateLimitFilter(1, true, clock);

        assertEquals(200, call(filter, "10.0.0.1").getStatus());
        assertEquals(429, call(filter, "10.0.0.1").getStatus());

        clock.advanceSeconds(30);
        assertEquals(200, call(filter, "10.0.0.1").getStatus());
    }

    @Test
    void desabilitadoNaoLimitaNemAdicionaHeaders() throws Exception {
        RateLimitFilter filter = new RateLimitFilter(1, false, Clock.systemUTC());

        call(filter, "10.0.0.1");
        MockHttpServletResponse second = call(filter, "10.0.0.1");
        assertEquals(200, second.getStatus());
        assertEquals(null, second.getHeader("RateLimit-Limit"));
    }

    @Test
    void preflightCorsNaoConsomeCota() throws Exception {
        RateLimitFilter filter = new RateLimitFilter(1, true, Clock.systemUTC());
        MockHttpServletRequest options = new MockHttpServletRequest("OPTIONS", "/api/alunos");
        options.setRemoteAddr("10.0.0.9");
        filter.doFilter(options, new MockHttpServletResponse(), new MockFilterChain());

        MockHttpServletResponse get = call(filter, "10.0.0.9");
        assertEquals(200, get.getStatus());
        assertNotNull(get.getHeader("RateLimit-Limit"));
    }
}
