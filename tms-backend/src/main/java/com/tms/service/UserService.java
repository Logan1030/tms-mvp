package com.tms.service;

import com.tms.dto.UserCreateDTO;
import com.tms.dto.UserResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {
    String login(String username, String password);
    Page<UserResponseDTO> listUsers(Pageable pageable);
    UserResponseDTO getUserById(Long id);
    UserResponseDTO createUser(UserCreateDTO dto);
    UserResponseDTO updateUser(Long id, UserCreateDTO dto);
    void deleteUser(Long id);
}
