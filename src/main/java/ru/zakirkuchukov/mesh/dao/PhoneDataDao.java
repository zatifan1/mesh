package ru.zakirkuchukov.mesh.dao;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.zakirkuchukov.mesh.entity.PhoneData;

public interface PhoneDataDao extends JpaRepository<PhoneData, Long> {

    Optional<PhoneData> findByPhone(String phone);

    List<PhoneData> findAllByUserId(Long userId);

    Optional<PhoneData> findByIdAndUserId(Long id, Long userId);

    long countByUserId(Long userId);

    List<PhoneData> findAllByUserIdIn(List<Long> userIds);
}
