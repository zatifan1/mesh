package ru.zakirkuchukov.mesh.util;

import java.util.regex.Pattern;
import ru.zakirkuchukov.mesh.exception.BadRequestException;

public final class PhoneUtils {

    private static final Pattern PHONE_PLUS7_PATTERN = Pattern.compile("^\\+7\\d{10}$");
    private static final Pattern PHONE_8_PATTERN = Pattern.compile("^8\\d{10}$");

    private PhoneUtils() {
    }

    public static String normalizeRuPhone(String phone) {
        String value = phone == null ? null : phone.trim();
        if (value == null || value.isBlank()) {
            throw new BadRequestException("Телефон обязателен");
        }
        if (PHONE_PLUS7_PATTERN.matcher(value).matches()) {
            return "7" + value.substring(2);
        }
        if (PHONE_8_PATTERN.matcher(value).matches()) {
            return "7" + value.substring(1);
        }
        throw new BadRequestException("Телефон должен быть в формате +7XXXXXXXXXX или 8XXXXXXXXXX");
    }
}
