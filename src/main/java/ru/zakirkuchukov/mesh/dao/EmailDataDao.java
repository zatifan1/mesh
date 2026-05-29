package ru.zakirkuchukov.mesh.dao;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.zakirkuchukov.mesh.entity.EmailData;

public interface EmailDataDao extends JpaRepository<EmailData, Long> {

    Optional<EmailData> findByEmail(String email);

    List<EmailData> findAllByUserId(Long userId);

    Optional<EmailData> findByIdAndUserId(Long id, Long userId);

    long countByUserId(Long userId);

    List<EmailData> findAllByUserIdIn(List<Long> userIds);
}
