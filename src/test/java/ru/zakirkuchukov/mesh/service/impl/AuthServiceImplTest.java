package ru.zakirkuchukov.mesh.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.zakirkuchukov.mesh.dao.EmailDataDao;
import ru.zakirkuchukov.mesh.dao.PhoneDataDao;
import ru.zakirkuchukov.mesh.entity.EmailData;
import ru.zakirkuchukov.mesh.entity.PhoneData;
import ru.zakirkuchukov.mesh.entity.User;
import ru.zakirkuchukov.mesh.exception.BadRequestException;
import ru.zakirkuchukov.mesh.exception.UnauthorizedException;
import ru.zakirkuchukov.mesh.security.JwtService;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private EmailDataDao emailDataDao;
    @Mock
    private PhoneDataDao phoneDataDao;
    @Mock
    private JwtService jwtService;

    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        authService = new AuthServiceImpl(emailDataDao, phoneDataDao, jwtService);
    }

    @Test
    void issueTokenShouldReturnTokenForValidEmailAuth() {
        User user = user(1001L, "password01");
        EmailData emailData = new EmailData();
        emailData.setUser(user);
        emailData.setEmail("zakir.kuchukov@example.com");
        when(emailDataDao.findByEmail("zakir.kuchukov@example.com")).thenReturn(Optional.of(emailData));
        when(jwtService.generateToken(1001L)).thenReturn("token-1001");

        String token = authService.issueToken("zakir.kuchukov@example.com", null, "password01");

        assertEquals("token-1001", token);
        verify(jwtService).generateToken(1001L);
    }

    @Test
    void issueTokenShouldReturnTokenForPhoneWithPlus7() {
        User user = user(1001L, "password01");
        PhoneData phoneData = new PhoneData();
        phoneData.setUser(user);
        phoneData.setPhone("79207865432");
        when(phoneDataDao.findByPhone("79207865432")).thenReturn(Optional.of(phoneData));
        when(jwtService.generateToken(1001L)).thenReturn("token-1001");

        String token = authService.issueToken(null, "+79207865432", "password01");

        assertEquals("token-1001", token);
        verify(jwtService).generateToken(1001L);
    }

    @Test
    void issueTokenShouldFailForInvalidPhoneFormat() {
        assertThrows(
                BadRequestException.class,
                () -> authService.issueToken(null, "12345", "password01")
        );
        verify(phoneDataDao, never()).findByPhone("12345");
    }

    @Test
    void issueTokenShouldFailForShortPassword() {
        assertThrows(
                BadRequestException.class,
                () -> authService.issueToken("zakir.kuchukov@example.com", null, "short")
        );
        verify(emailDataDao, never()).findByEmail("zakir.kuchukov@example.com");
    }

    @Test
    void issueTokenShouldFailForWrongPassword() {
        User user = user(1001L, "password01");
        EmailData emailData = new EmailData();
        emailData.setUser(user);
        emailData.setEmail("zakir.kuchukov@example.com");
        when(emailDataDao.findByEmail("zakir.kuchukov@example.com")).thenReturn(Optional.of(emailData));

        assertThrows(
                UnauthorizedException.class,
                () -> authService.issueToken("zakir.kuchukov@example.com", null, "passwordXX")
        );
        verify(jwtService, never()).generateToken(1001L);
    }

    private User user(Long id, String password) {
        User user = new User();
        user.setId(id);
        user.setName("User " + id);
        user.setDateOfBirth(LocalDate.of(1993, 5, 1));
        user.setPassword(password);
        return user;
    }
}
