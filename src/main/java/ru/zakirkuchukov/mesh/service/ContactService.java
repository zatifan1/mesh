package ru.zakirkuchukov.mesh.service;

import java.util.List;
import ru.zakirkuchukov.mesh.api.dto.ContactResponse;

public interface ContactService {

    List<ContactResponse> getEmails(Long actorUserId);

    ContactResponse addEmail(Long actorUserId, String email);

    ContactResponse updateEmail(Long actorUserId, Long emailId, String email);

    void deleteEmail(Long actorUserId, Long emailId);

    List<ContactResponse> getPhones(Long actorUserId);

    ContactResponse addPhone(Long actorUserId, String phone);

    ContactResponse updatePhone(Long actorUserId, Long phoneId, String phone);

    void deletePhone(Long actorUserId, Long phoneId);
}
