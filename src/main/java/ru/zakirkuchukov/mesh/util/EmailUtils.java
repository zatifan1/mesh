package ru.zakirkuchukov.mesh.util;

import java.util.regex.Pattern;
import ru.zakirkuchukov.mesh.exception.BadRequestException;

public final class EmailUtils {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private EmailUtils() {
    }

    public static String normalizeEmail(String email) {
        String value = email == null ? null : email.trim().toLowerCase();
        if (value == null || value.isBlank()) {
            throw new BadRequestException("Email обязателен");
        }
        if (value.length() > 200 || !EMAIL_PATTERN.matcher(value).matches()) {
            throw new BadRequestException("Некорректный email");
        }
        return value;
    }
}
