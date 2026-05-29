package ru.zakirkuchukov.mesh.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.zakirkuchukov.mesh.dao.AccountDao;
import ru.zakirkuchukov.mesh.service.BalanceAccrualService;

@Service
@RequiredArgsConstructor
public class BalanceAccrualServiceImpl implements BalanceAccrualService {

    private final AccountDao accountDao;

    @Override
    @Transactional
    public int accrueBalances() {
        return accountDao.accrueBalances();
    }
}
