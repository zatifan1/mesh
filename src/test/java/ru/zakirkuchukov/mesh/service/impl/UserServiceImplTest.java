package ru.zakirkuchukov.mesh.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import ru.zakirkuchukov.mesh.api.dto.UserSearchRequest;
import ru.zakirkuchukov.mesh.api.dto.UserSearchResponse;
import ru.zakirkuchukov.mesh.dao.EmailDataDao;
import ru.zakirkuchukov.mesh.dao.PhoneDataDao;
import ru.zakirkuchukov.mesh.dao.UserDao;
import ru.zakirkuchukov.mesh.entity.EmailData;
import ru.zakirkuchukov.mesh.entity.PhoneData;
import ru.zakirkuchukov.mesh.entity.User;
import ru.zakirkuchukov.mesh.exception.BadRequestException;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserDao userDao;
    @Mock
    private EmailDataDao emailDataDao;
    @Mock
    private PhoneDataDao phoneDataDao;

    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        userService = new UserServiceImpl(userDao, emailDataDao, phoneDataDao);
    }

    @Test
    void searchUsersShouldReturnUsersWithContacts() {
        UserSearchRequest request = new UserSearchRequest();
        request.setName("Za");
        PageRequest pageable = PageRequest.of(0, 10);

        User user = new User();
        user.setId(1001L);
        user.setName("Zakir Kuchukov");
        user.setDateOfBirth(LocalDate.of(1993, 5, 1));
        user.setPassword("password01");

        when(userDao.findAll(any(org.springframework.data.jpa.domain.Specification.class), any(org.springframework.data.domain.Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(user), pageable, 1));

        EmailData emailData = new EmailData();
        emailData.setUser(user);
        emailData.setEmail("zakir.kuchukov@example.com");
        when(emailDataDao.findAllByUserIdIn(List.of(1001L))).thenReturn(List.of(emailData));

        PhoneData phoneData = new PhoneData();
        phoneData.setUser(user);
        phoneData.setPhone("79207865432");
        when(phoneDataDao.findAllByUserIdIn(List.of(1001L))).thenReturn(List.of(phoneData));

        Page<UserSearchResponse> result = userService.searchUsers(request, pageable);

        assertEquals(1, result.getTotalElements());
        UserSearchResponse dto = result.getContent().get(0);
        assertEquals(1001L, dto.getId());
        assertEquals("Zakir Kuchukov", dto.getName());
        assertEquals(List.of("zakir.kuchukov@example.com"), dto.getEmails());
        assertEquals(List.of("79207865432"), dto.getPhones());
    }

    @Test
    void searchUsersShouldFailForInvalidPhoneFilter() {
        UserSearchRequest request = new UserSearchRequest();
        request.setPhone("12345");

        assertThrows(BadRequestException.class, () -> userService.searchUsers(request, PageRequest.of(0, 10)));
        verify(userDao, never()).findAll(any(org.springframework.data.jpa.domain.Specification.class), any(org.springframework.data.domain.Pageable.class));
    }
}
