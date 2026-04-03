package com.tms.service.impl;

import com.tms.context.CurrentUser;
import com.tms.context.CurrentUserContext;
import com.tms.dto.UserCreateDTO;
import com.tms.dto.UserResponseDTO;
import com.tms.entity.TmsUser;
import com.tms.repository.TmsUserRepository;
import com.tms.service.OperationLogService;
import com.tms.service.UserService;
import com.tms.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    
    private final TmsUserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder;
    private final OperationLogService operationLogService;
    
    @Override
    public String login(String username, String password) {
        TmsUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户名或密码错误"));
        
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }
        
        if (!"ACTIVE".equals(user.getStatus())) {
            throw new RuntimeException("账号已被禁用");
        }
        
        String token = jwtUtil.generateToken(user.getUsername(), user.getRole());
        log.info("用户登录成功: {}", username);
        
        // 记录登录日志
        operationLogService.log(user.getId(), user.getUsername(), "LOGIN", "USER", user.getId(), "用户登录", null);
        
        return token;
    }
    
    @Override
    public Page<UserResponseDTO> listUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(UserResponseDTO::fromEntity);
    }
    
    @Override
    public UserResponseDTO getUserById(Long id) {
        TmsUser user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        return UserResponseDTO.fromEntity(user);
    }
    
    @Override
    @Transactional
    public UserResponseDTO createUser(UserCreateDTO dto) {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new RuntimeException("用户名已存在");
        }
        
        TmsUser user = new TmsUser();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRealName(dto.getRealName());
        user.setPhone(dto.getPhone());
        user.setRole(dto.getRole() != null ? dto.getRole() : "OPERATOR");
        user.setStatus("ACTIVE");
        
        TmsUser saved = userRepository.save(user);
        log.info("创建用户: {}", dto.getUsername());
        
        CurrentUser currentUser = CurrentUserContext.get();
        if (currentUser != null) {
            operationLogService.log(currentUser.getId(), currentUser.getUsername(), "CREATE_USER", "USER", saved.getId(), "创建用户: " + dto.getUsername(), null);
        }
        
        return UserResponseDTO.fromEntity(saved);
    }
    
    @Override
    @Transactional
    public UserResponseDTO updateUser(Long id, UserCreateDTO dto) {
        TmsUser user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        if (dto.getRealName() != null) user.setRealName(dto.getRealName());
        if (dto.getPhone() != null) user.setPhone(dto.getPhone());
        if (dto.getRole() != null) user.setRole(dto.getRole());
        if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        
        TmsUser saved = userRepository.save(user);
        log.info("更新用户: {}", dto.getUsername());
        
        CurrentUser currentUser = CurrentUserContext.get();
        if (currentUser != null) {
            operationLogService.log(currentUser.getId(), currentUser.getUsername(), "UPDATE_USER", "USER", id, "更新用户: " + dto.getUsername(), null);
        }
        
        return UserResponseDTO.fromEntity(saved);
    }
    
    @Override
    @Transactional
    public void deleteUser(Long id) {
        TmsUser user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        user.setStatus("DISABLED");
        userRepository.save(user);
        log.info("禁用用户: {}", user.getUsername());
        
        CurrentUser currentUser = CurrentUserContext.get();
        if (currentUser != null) {
            operationLogService.log(currentUser.getId(), currentUser.getUsername(), "DELETE_USER", "USER", id, "禁用用户: " + user.getUsername(), null);
        }
    }
}
