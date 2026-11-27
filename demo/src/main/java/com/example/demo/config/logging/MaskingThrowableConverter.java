package com.example.demo.config.logging;

import com.example.demo.util.LogSanitizer;

import ch.qos.logback.classic.pattern.ExtendedThrowableProxyConverter;
import ch.qos.logback.classic.spi.IThrowableProxy;

/**
 * Conversor de stack trace que também passa pelo {@link LogSanitizer}: mensagens de
 * exceção do banco (ex.: "Duplicate entry '123.456.789-09'") não vazam para o log.
 */
public class MaskingThrowableConverter extends ExtendedThrowableProxyConverter {

    @Override
    protected String throwableProxyToString(IThrowableProxy proxy) {
        return LogSanitizer.sanitize(super.throwableProxyToString(proxy));
    }
}
