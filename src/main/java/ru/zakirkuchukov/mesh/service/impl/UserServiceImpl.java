package ru.zakirkuchukov.mesh.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.zakirkuchukov.mesh.api.dto.UserSearchRequest;
import ru.zakirkuchukov.mesh.api.dto.UserSearchResponse;
import ru.zakirkuchukov.mesh.dao.EmailDataDao;
import ru.zakirkuchukov.mesh.dao.PhoneDataDao;
import ru.zakirkuchukov.mesh.dao.UserDao;
import ru.zakirkuchukov.mesh.entity.EmailData;
import ru.zakirkuchukov.mesh.entity.PhoneData;
import ru.zakirkuchukov.mesh.entity.User;
import ru.zakirkuchukov.mesh.service.UserService;
import ru.zakirkuchukov.mesh.util.EmailUtils;
import ru.zakirkuchukov.mesh.util.PhoneUtils;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserDao userDao;
    private final EmailDataDao emailDataDao;
    private final PhoneDataDao phoneDataDao;

    @Override
    @Transactional(readOnly = true)
    public Page<UserSearchResponse> searchUsers(UserSearchRequest request, Pageable pageable) {
        log.info("Поиск пользователей: request={}, pageable={}", request, pageable);
        Specification<User> specification = buildSpecification(request);
        Page<User> usersPage = userDao.findAll(specification, pageable);
        List<Long> userIds = usersPage.getContent().stream().map(User::getId).collect(Collectors.toList());

        Map<Long, List<String>> emailsByUserId = loadEmails(userIds);
        Map<Long, List<String>> phonesByUserId = loadPhones(userIds);

        Page<UserSearchResponse> result = usersPage.map(user -> new UserSearchResponse(
                user.getId(),
                user.getName(),
                user.getDateOfBirth(),
                emailsByUserId.getOrDefault(user.getId(), List.of()),
                phonesByUserId.getOrDefault(user.getId(), List.of())
        ));
        log.info("Поиск пользователей завершен: totalElements={}, pageElements={}",
                result.getTotalElements(), result.getNumberOfElements());
        return result;
    }

    private Specification<User> buildSpecification(UserSearchRequest request) {
        Specification<User> specification = Specification.where(null);

        if (request.getDateOfBirth() != null) {
            specification = specification.and((root, query, cb) -> cb.greaterThan(root.get("dateOfBirth"), request.getDateOfBirth()));
        }

        if (request.getName() != null && !request.getName().isBlank()) {
            String normalizedName = request.getName().trim();
            specification = specification.and((root, query, cb) -> cb.like(root.get("name"), normalizedName + "%"));
        }

        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            String normalizedEmail = EmailUtils.normalizeEmail(request.getEmail());
            specification = specification.and((root, query, cb) -> {
                var subquery = query.subquery(Long.class);
                var emailRoot = subquery.from(EmailData.class);
                subquery.select(emailRoot.get("user").get("id"));
                subquery.where(
                        cb.equal(emailRoot.get("user").get("id"), root.get("id")),
                        cb.equal(emailRoot.get("email"), normalizedEmail)
                );
                return cb.exists(subquery);
            });
        }

        if (request.getPhone() != null && !request.getPhone().isBlank()) {
            String normalizedPhone = PhoneUtils.normalizeRuPhone(request.getPhone());
            specification = specification.and((root, query, cb) -> {
                var subquery = query.subquery(Long.class);
                var phoneRoot = subquery.from(PhoneData.class);
                subquery.select(phoneRoot.get("user").get("id"));
                subquery.where(
                        cb.equal(phoneRoot.get("user").get("id"), root.get("id")),
                        cb.equal(phoneRoot.get("phone"), normalizedPhone)
                );
                return cb.exists(subquery);
            });
        }

        return specification;
    }

    private Map<Long, List<String>> loadEmails(List<Long> userIds) {
        if (userIds.isEmpty()) {
            return Map.of();
        }
        Map<Long, List<String>> grouped = new LinkedHashMap<>();
        for (EmailData emailData : emailDataDao.findAllByUserIdIn(userIds)) {
            grouped.computeIfAbsent(emailData.getUser().getId(), ignored -> new ArrayList<>()).add(emailData.getEmail());
        }
        return grouped;
    }

    private Map<Long, List<String>> loadPhones(List<Long> userIds) {
        if (userIds.isEmpty()) {
            return Map.of();
        }
        Map<Long, List<String>> grouped = new HashMap<>();
        for (PhoneData phoneData : phoneDataDao.findAllByUserIdIn(userIds)) {
            grouped.computeIfAbsent(phoneData.getUser().getId(), ignored -> new ArrayList<>()).add(phoneData.getPhone());
        }
        return grouped;
    }
}
