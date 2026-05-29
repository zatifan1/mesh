package ru.zakirkuchukov.mesh.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.zakirkuchukov.mesh.dao.AccountDao;
import ru.zakirkuchukov.mesh.entity.Account;
import ru.zakirkuchukov.mesh.entity.User;
import ru.zakirkuchukov.mesh.exception.BadRequestException;
import ru.zakirkuchukov.mesh.exception.NotFoundException;

@ExtendWith(MockitoExtension.class)
class TransferServiceImplTest {

    @Mock
    private AccountDao accountDao;

    private TransferServiceImpl transferService;

    @BeforeEach
    void setUp() {
        transferService = new TransferServiceImpl(accountDao);
    }

    @Test
    void transferShouldMoveMoneyBetweenAccounts() {
        Account sender = account(1001L, "100.00");
        Account receiver = account(1002L, "50.00");
        when(accountDao.findByUserIdForUpdate(1001L)).thenReturn(Optional.of(sender));
        when(accountDao.findByUserIdForUpdate(1002L)).thenReturn(Optional.of(receiver));

        transferService.transfer(1001L, 1002L, new BigDecimal("10.00"));

        assertEquals(new BigDecimal("90.00"), sender.getBalance());
        assertEquals(new BigDecimal("60.00"), receiver.getBalance());
        verify(accountDao).save(sender);
        verify(accountDao).save(receiver);
    }

    @Test
    void transferShouldFailWhenInsufficientFunds() {
        Account sender = account(1001L, "5.00");
        Account receiver = account(1002L, "50.00");
        when(accountDao.findByUserIdForUpdate(1001L)).thenReturn(Optional.of(sender));
        when(accountDao.findByUserIdForUpdate(1002L)).thenReturn(Optional.of(receiver));

        assertThrows(
                BadRequestException.class,
                () -> transferService.transfer(1001L, 1002L, new BigDecimal("10.00"))
        );
        verify(accountDao, never()).save(any(Account.class));
    }

    @Test
    void transferShouldFailForSameUser() {
        assertThrows(
                BadRequestException.class,
                () -> transferService.transfer(1001L, 1001L, new BigDecimal("1.00"))
        );
        verify(accountDao, never()).findByUserIdForUpdate(any());
    }

    @Test
    void transferShouldFailWhenAccountMissing() {
        when(accountDao.findByUserIdForUpdate(1001L)).thenReturn(Optional.of(account(1001L, "20.00")));
        when(accountDao.findByUserIdForUpdate(1002L)).thenReturn(Optional.empty());

        assertThrows(
                NotFoundException.class,
                () -> transferService.transfer(1001L, 1002L, new BigDecimal("1.00"))
        );
    }

    private Account account(Long userId, String balance) {
        User user = new User();
        user.setId(userId);
        user.setName("User " + userId);
        user.setDateOfBirth(LocalDate.of(1990, 1, 1));
        user.setPassword("password01");

        Account account = new Account();
        account.setId(10000L + userId);
        account.setUser(user);
        account.setBalance(new BigDecimal(balance));
        account.setInitialBalance(new BigDecimal(balance));
        return account;
    }
}
