package ru.zakirkuchukov.mesh.service.impl;

import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.zakirkuchukov.mesh.api.dto.ContactResponse;
import ru.zakirkuchukov.mesh.dao.EmailDataDao;
import ru.zakirkuchukov.mesh.dao.PhoneDataDao;
import ru.zakirkuchukov.mesh.dao.UserDao;
import ru.zakirkuchukov.mesh.entity.EmailData;
import ru.zakirkuchukov.mesh.entity.PhoneData;
import ru.zakirkuchukov.mesh.entity.User;
import ru.zakirkuchukov.mesh.exception.BadRequestException;
import ru.zakirkuchukov.mesh.exception.ConflictException;
import ru.zakirkuchukov.mesh.exception.ForbiddenException;
import ru.zakirkuchukov.mesh.exception.NotFoundException;
import ru.zakirkuchukov.mesh.service.ContactService;
import ru.zakirkuchukov.mesh.util.EmailUtils;
import ru.zakirkuchukov.mesh.util.PhoneUtils;

@Service
@Slf4j
@RequiredArgsConstructor
public class ContactServiceImpl implements ContactService {

    private final UserDao userDao;
    private final EmailDataDao emailDataDao;
    private final PhoneDataDao phoneDataDao;

    @Override
    @Cacheable(cacheNames = "userEmails", key = "#actorUserId")
    @Transactional(readOnly = true)
    public List<ContactResponse> getEmails(Long actorUserId) {
        assertUserExists(actorUserId);
        List<ContactResponse> result = emailDataDao.findAllByUserId(actorUserId).stream()
                .map(item -> new ContactResponse(item.getId(), item.getEmail()))
                .collect(Collectors.toList());
        log.info("Получены email пользователя: userId={}, count={}", actorUserId, result.size());
        return result;
    }

    @Override
    @Caching(evict = {
            @CacheEvict(cacheNames = "userEmails", key = "#actorUserId")
    })
    @Transactional
    public ContactResponse addEmail(Long actorUserId, String email) {
        User user = getExistingUser(actorUserId);
        String normalizedEmail = EmailUtils.normalizeEmail(email);

        emailDataDao.findByEmail(normalizedEmail).ifPresent(existing -> {
            throw new ConflictException("Email уже используется другим пользователем");
        });

        EmailData entity = new EmailData();
        entity.setUser(user);
        entity.setEmail(normalizedEmail);
        EmailData saved = emailDataDao.save(entity);
        log.info("Email добавлен: userId={}, emailId={}", actorUserId, saved.getId());
        return new ContactResponse(saved.getId(), saved.getEmail());
    }

    @Override
    @Caching(evict = {
            @CacheEvict(cacheNames = "userEmails", key = "#actorUserId")
    })
    @Transactional
    public ContactResponse updateEmail(Long actorUserId, Long emailId, String email) {
        String normalizedEmail = EmailUtils.normalizeEmail(email);
        EmailData entity = emailDataDao.findById(emailId)
                .orElseThrow(() -> new NotFoundException("Email не найден"));

        ensureOwnership(actorUserId, entity.getUser().getId());

        emailDataDao.findByEmail(normalizedEmail).ifPresent(existing -> {
            if (!existing.getId().equals(entity.getId())) {
                throw new ConflictException("Email уже используется другим пользователем");
            }
        });

        entity.setEmail(normalizedEmail);
        EmailData saved = emailDataDao.save(entity);
        log.info("Email обновлен: userId={}, emailId={}", actorUserId, saved.getId());
        return new ContactResponse(saved.getId(), saved.getEmail());
    }

    @Override
    @Caching(evict = {
            @CacheEvict(cacheNames = "userEmails", key = "#actorUserId")
    })
    @Transactional
    public void deleteEmail(Long actorUserId, Long emailId) {
        EmailData entity = emailDataDao.findById(emailId)
                .orElseThrow(() -> new NotFoundException("Email не найден"));

        ensureOwnership(actorUserId, entity.getUser().getId());
        if (emailDataDao.countByUserId(actorUserId) <= 1) {
            throw new BadRequestException("У пользователя должен остаться хотя бы один email");
        }

        emailDataDao.delete(entity);
        log.info("Email удален: userId={}, emailId={}", actorUserId, emailId);
    }

    @Override
    @Cacheable(cacheNames = "userPhones", key = "#actorUserId")
    @Transactional(readOnly = true)
    public List<ContactResponse> getPhones(Long actorUserId) {
        assertUserExists(actorUserId);
        List<ContactResponse> result = phoneDataDao.findAllByUserId(actorUserId).stream()
                .map(item -> new ContactResponse(item.getId(), item.getPhone()))
                .collect(Collectors.toList());
        log.info("Получены phone пользователя: userId={}, count={}", actorUserId, result.size());
        return result;
    }

    @Override
    @Caching(evict = {
            @CacheEvict(cacheNames = "userPhones", key = "#actorUserId")
    })
    @Transactional
    public ContactResponse addPhone(Long actorUserId, String phone) {
        User user = getExistingUser(actorUserId);
        String normalizedPhone = PhoneUtils.normalizeRuPhone(phone);

        phoneDataDao.findByPhone(normalizedPhone).ifPresent(existing -> {
            throw new ConflictException("Телефон уже используется другим пользователем");
        });

        PhoneData entity = new PhoneData();
        entity.setUser(user);
        entity.setPhone(normalizedPhone);
        PhoneData saved = phoneDataDao.save(entity);
        log.info("Phone добавлен: userId={}, phoneId={}", actorUserId, saved.getId());
        return new ContactResponse(saved.getId(), saved.getPhone());
    }

    @Override
    @Caching(evict = {
            @CacheEvict(cacheNames = "userPhones", key = "#actorUserId")
    })
    @Transactional
    public ContactResponse updatePhone(Long actorUserId, Long phoneId, String phone) {
        String normalizedPhone = PhoneUtils.normalizeRuPhone(phone);
        PhoneData entity = phoneDataDao.findById(phoneId)
                .orElseThrow(() -> new NotFoundException("Телефон не найден"));

        ensureOwnership(actorUserId, entity.getUser().getId());

        phoneDataDao.findByPhone(normalizedPhone).ifPresent(existing -> {
            if (!existing.getId().equals(entity.getId())) {
                throw new ConflictException("Телефон уже используется другим пользователем");
            }
        });

        entity.setPhone(normalizedPhone);
        PhoneData saved = phoneDataDao.save(entity);
        log.info("Phone обновлен: userId={}, phoneId={}", actorUserId, saved.getId());
        return new ContactResponse(saved.getId(), saved.getPhone());
    }

    @Override
    @Caching(evict = {
            @CacheEvict(cacheNames = "userPhones", key = "#actorUserId")
    })
    @Transactional
    public void deletePhone(Long actorUserId, Long phoneId) {
        PhoneData entity = phoneDataDao.findById(phoneId)
                .orElseThrow(() -> new NotFoundException("Телефон не найден"));

        ensureOwnership(actorUserId, entity.getUser().getId());
        if (phoneDataDao.countByUserId(actorUserId) <= 1) {
            throw new BadRequestException("У пользователя должен остаться хотя бы один phone");
        }

        phoneDataDao.delete(entity);
        log.info("Phone удален: userId={}, phoneId={}", actorUserId, phoneId);
    }

    private User getExistingUser(Long userId) {
        return userDao.findById(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь не найден"));
    }

    private void assertUserExists(Long userId) {
        if (!userDao.existsById(userId)) {
            throw new NotFoundException("Пользователь не найден");
        }
    }

    private void ensureOwnership(Long actorUserId, Long ownerUserId) {
        if (!actorUserId.equals(ownerUserId)) {
            throw new ForbiddenException("Можно изменять только свои контакты");
        }
    }
}
