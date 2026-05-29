package ru.zakirkuchukov.mesh.scheduler;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.zakirkuchukov.mesh.service.BalanceAccrualService;

@ExtendWith(MockitoExtension.class)
class BalanceAccrualSchedulerTest {

    @Mock
    private BalanceAccrualService balanceAccrualService;

    @Test
    void increaseBalancesShouldCallService() {
        when(balanceAccrualService.accrueBalances()).thenReturn(2);
        BalanceAccrualScheduler scheduler = new BalanceAccrualScheduler(balanceAccrualService);

        scheduler.increaseBalances();

        verify(balanceAccrualService).accrueBalances();
    }
}
