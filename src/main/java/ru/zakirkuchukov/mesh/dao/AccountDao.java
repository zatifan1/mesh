package ru.zakirkuchukov.mesh.dao;

import java.util.Optional;
import javax.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.zakirkuchukov.mesh.entity.Account;

public interface AccountDao extends JpaRepository<Account, Long> {

    Optional<Account> findByUserId(Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Account a where a.user.id = :userId")
    Optional<Account> findByUserIdForUpdate(@Param("userId") Long userId);

    @Modifying
    @Query(
            value = "update account " +
                    "set balance = least(balance * 1.10, initial_balance * 2.07) " +
                    "where balance < initial_balance * 2.07",
            nativeQuery = true
    )
    int accrueBalances();
}
