package ru.zakirkuchukov.mesh.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.zakirkuchukov.mesh.dao.AccountDao;

@ExtendWith(MockitoExtension.class)
class BalanceAccrualServiceImplTest {

    @Mock
    private AccountDao accountDao;

    private BalanceAccrualServiceImpl balanceAccrualService;

    @BeforeEach
    void setUp() {
        balanceAccrualService = new BalanceAccrualServiceImpl(accountDao);
    }

    @Test
    void accrueBalancesShouldReturnUpdatedRowsCount() {
        when(accountDao.accrueBalances()).thenReturn(3);

        int updated = balanceAccrualService.accrueBalances();

        assertEquals(3, updated);
        verify(accountDao).accrueBalances();
    }
}
