package ru.zakirkuchukov.mesh.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.zakirkuchukov.mesh.dao.EmailDataDao;
import ru.zakirkuchukov.mesh.dao.PhoneDataDao;
import ru.zakirkuchukov.mesh.entity.User;
import ru.zakirkuchukov.mesh.exception.BadRequestException;
import ru.zakirkuchukov.mesh.exception.UnauthorizedException;
import ru.zakirkuchukov.mesh.security.JwtService;
import ru.zakirkuchukov.mesh.service.AuthService;
import ru.zakirkuchukov.mesh.util.EmailUtils;
import ru.zakirkuchukov.mesh.util.PhoneUtils;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final EmailDataDao emailDataDao;
    private final PhoneDataDao phoneDataDao;
    private final JwtService jwtService;

    @Override
    @Transactional(readOnly = true)
    public String issueToken(String email, String phone, String password) {
        if (password == null || password.isBlank()) {
            throw new BadRequestException("Пароль обязателен");
        }
        if (password.length() < 8 || password.length() > 500) {
            throw new BadRequestException("Длина пароля должна быть от 8 до 500 символов");
        }

        boolean hasEmail = email != null && !email.isBlank();
        boolean hasPhone = phone != null && !phone.isBlank();
        if (hasEmail == hasPhone) {
            throw new BadRequestException("Передайте либо email, либо phone");
        }

        String authMethod = hasEmail ? "email" : "phone";
        log.info("Запрос на выдачу JWT: method={}", authMethod);

        User user = hasEmail ? findByEmail(email) : findByPhone(phone);
        if (!user.getPassword().equals(password)) {
            log.warn("Ошибка аутентификации: userId={}, reason=wrong_password", user.getId());
            throw new UnauthorizedException("Неверные учетные данные");
        }

        String token = jwtService.generateToken(user.getId());
        log.info("JWT выдан: userId={}, method={}", user.getId(), authMethod);
        return token;
    }

    private User findByEmail(String email) {
        String normalizedEmail = EmailUtils.normalizeEmail(email);
        return emailDataDao.findByEmail(normalizedEmail)
                .map(contact -> contact.getUser())
                .orElseThrow(() -> {
                    log.warn("Ошибка аутентификации: method=email, reason=user_not_found");
                    return new UnauthorizedException("Неверные учетные данные");
                });
    }

    private User findByPhone(String phone) {
        String normalizedPhone = PhoneUtils.normalizeRuPhone(phone);
        return phoneDataDao.findByPhone(normalizedPhone)
                .map(contact -> contact.getUser())
                .orElseThrow(() -> {
                    log.warn("Ошибка аутентификации: method=phone, reason=user_not_found");
                    return new UnauthorizedException("Неверные учетные данные");
                });
    }
}
