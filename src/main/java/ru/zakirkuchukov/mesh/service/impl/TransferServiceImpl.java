package ru.zakirkuchukov.mesh.service.impl;

import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.zakirkuchukov.mesh.dao.AccountDao;
import ru.zakirkuchukov.mesh.entity.Account;
import ru.zakirkuchukov.mesh.exception.BadRequestException;
import ru.zakirkuchukov.mesh.exception.NotFoundException;
import ru.zakirkuchukov.mesh.service.TransferService;

@Service
@Slf4j
@RequiredArgsConstructor
public class TransferServiceImpl implements TransferService {

    private final AccountDao accountDao;

    @Override
    @Transactional
    public void transfer(Long fromUserId, Long toUserId, BigDecimal amount) {
        validateInput(fromUserId, toUserId, amount);
        log.info("Старт перевода: fromUserId={}, toUserId={}, amount={}", fromUserId, toUserId, amount);

        // Всегда блокируем счета в одном и том же порядке,
        // чтобы избежать дедлоков при встречных переводах (A->B и B->A).
        Long firstLockId = Math.min(fromUserId, toUserId);
        Long secondLockId = Math.max(fromUserId, toUserId);

        Account firstLocked = getAccountForUpdate(firstLockId);
        Account secondLocked = getAccountForUpdate(secondLockId);

        // После детерминированной блокировки возвращаем бизнес-роли
        // "отправитель/получатель" для уже заблокированных счетов.
        Account sender = fromUserId.equals(firstLockId) ? firstLocked : secondLocked;
        Account receiver = toUserId.equals(firstLockId) ? firstLocked : secondLocked;

        if (sender.getBalance().compareTo(amount) < 0) {
            log.warn("Отклонен перевод: fromUserId={}, toUserId={}, amount={}, reason=insufficient_funds",
                    fromUserId, toUserId, amount);
            throw new BadRequestException("Недостаточно средств для перевода");
        }

        sender.setBalance(sender.getBalance().subtract(amount));
        receiver.setBalance(receiver.getBalance().add(amount));

        accountDao.save(sender);
        accountDao.save(receiver);
        log.info("Перевод выполнен: fromUserId={}, toUserId={}, amount={}, senderBalance={}, receiverBalance={}",
                fromUserId, toUserId, amount, sender.getBalance(), receiver.getBalance());
    }

    private void validateInput(Long fromUserId, Long toUserId, BigDecimal amount) {
        if (fromUserId == null || toUserId == null) {
            throw new BadRequestException("fromUserId и toUserId обязательны");
        }
        if (fromUserId.equals(toUserId)) {
            throw new BadRequestException("Нельзя переводить самому себе");
        }
        if (amount == null || amount.signum() <= 0) {
            throw new BadRequestException("Сумма перевода должна быть больше нуля");
        }
        if (amount.scale() > 2) {
            throw new BadRequestException("Сумма должна быть с точностью до копеек");
        }
    }

    private Account getAccountForUpdate(Long userId) {
        return accountDao.findByUserIdForUpdate(userId)
                .orElseThrow(() -> new NotFoundException("Счет пользователя не найден: " + userId));
    }
}
