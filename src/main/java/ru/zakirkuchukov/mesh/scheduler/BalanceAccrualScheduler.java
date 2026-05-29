package ru.zakirkuchukov.mesh.scheduler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.zakirkuchukov.mesh.service.BalanceAccrualService;

@Slf4j
@Component
@lombok.RequiredArgsConstructor
public class BalanceAccrualScheduler {

    private final BalanceAccrualService balanceAccrualService;

    @Scheduled(fixedDelay = 30_000L)
    public void increaseBalances() {
        int updated = balanceAccrualService.accrueBalances();
        if (updated > 0) {
            log.info("Начисление баланса выполнено: updatedAccounts={}", updated);
        } else {
            log.debug("Начисление баланса: изменений нет");
        }
    }
}
