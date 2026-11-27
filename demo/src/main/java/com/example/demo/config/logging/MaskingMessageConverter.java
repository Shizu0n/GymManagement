package com.example.demo.config.logging;

import com.example.demo.util.LogSanitizer;

import ch.qos.logback.classic.pattern.MessageConverter;
import ch.qos.logback.classic.spi.ILoggingEvent;

/**
 * Conversor do Logback para %m/%msg/%message: toda mensagem de log (inclusive de
 * Hibernate e Spring) passa pelo {@link LogSanitizer} antes de ser escrita.
 * Registrado em logback-spring.xml.
 */
public class MaskingMessageConverter extends MessageConverter {

    @Override
    public String convert(ILoggingEvent event) {
        return LogSanitizer.sanitize(super.convert(event));
    }
}
