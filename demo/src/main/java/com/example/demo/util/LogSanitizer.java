package com.example.demo.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Mascara dados sensíveis antes de irem para o log.
 *
 * Cobre: CPF (o cadastro de alunos usa CPF), e-mail, credenciais em URLs de conexão
 * (usuario:senha@host), pares chave=valor com nome de segredo (senha, password, token,
 * secret, api_key, authorization) e tokens Bearer.
 */
public final class LogSanitizer {

    public static final String MASK = "***";

    private static final Pattern URL_USERINFO =
            Pattern.compile("(//[^/\\s:@]+):[^@\\s/]+@");
    private static final Pattern SECRET_PAIR = Pattern.compile(
            "(?i)\\b(password|passwd|pwd|senha|secret|token|api[_-]?key|authorization)(\\s*[=:]\\s*)((?:bearer\\s+)?[^&;,\\s'\"]+)");
    private static final Pattern BEARER =
            Pattern.compile("(?i)(bearer\\s+)[A-Za-z0-9._~+/=-]+");
    private static final Pattern EMAIL =
            Pattern.compile("([A-Za-z0-9])[A-Za-z0-9._%+-]*(@[A-Za-z0-9.-]+\\.[A-Za-z]{2,})");
    private static final Pattern CPF =
            Pattern.compile("(?<!\\d)\\d{3}\\.?\\d{3}\\.?\\d{3}-?\\d{2}(?!\\d)");

    private LogSanitizer() {
    }

    public static String sanitize(String message) {
        if (message == null || message.isEmpty()) {
            return message;
        }
        String result = URL_USERINFO.matcher(message).replaceAll("$1:" + Matcher.quoteReplacement(MASK) + "@");
        result = SECRET_PAIR.matcher(result).replaceAll("$1$2" + Matcher.quoteReplacement(MASK));
        result = BEARER.matcher(result).replaceAll("$1" + Matcher.quoteReplacement(MASK));
        result = EMAIL.matcher(result).replaceAll("$1" + Matcher.quoteReplacement(MASK) + "$2");
        result = CPF.matcher(result).replaceAll("***.***.***-**");
        return result;
    }

    public static String sanitize(Object value) {
        return value == null ? null : sanitize(String.valueOf(value));
    }
}
