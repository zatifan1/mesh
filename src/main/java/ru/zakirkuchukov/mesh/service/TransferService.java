package ru.zakirkuchukov.mesh.service;

import java.math.BigDecimal;

public interface TransferService {

    void transfer(Long fromUserId, Long toUserId, BigDecimal amount);
}
