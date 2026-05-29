package ru.zakirkuchukov.mesh.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ru.zakirkuchukov.mesh.api.dto.UserSearchRequest;
import ru.zakirkuchukov.mesh.api.dto.UserSearchResponse;

public interface UserService {

    Page<UserSearchResponse> searchUsers(UserSearchRequest request, Pageable pageable);
}
