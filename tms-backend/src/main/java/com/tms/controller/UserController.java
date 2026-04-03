package com.tms.controller;

import com.tms.dto.ApiResponse;
import com.tms.dto.UserCreateDTO;
import com.tms.dto.UserResponseDTO;
import com.tms.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class UserController {
    
    private final UserService userService;
    
    @GetMapping
    public ApiResponse<Page<UserResponseDTO>> listUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.info("查询用户列表: page={}, size={}", page, size);
        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");
        PageRequest pageable = PageRequest.of(page, size, sort);
        Page<UserResponseDTO> users = userService.listUsers(pageable);
        return ApiResponse.success(users);
    }
    
    @GetMapping("/{id}")
    public ApiResponse<UserResponseDTO> getUser(@PathVariable Long id) {
        log.info("获取用户详情: id={}", id);
        UserResponseDTO user = userService.getUserById(id);
        return ApiResponse.success(user);
    }
    
    @PostMapping
    public ApiResponse<UserResponseDTO> createUser(@Valid @RequestBody UserCreateDTO dto) {
        log.info("创建用户: username={}", dto.getUsername());
        UserResponseDTO user = userService.createUser(dto);
        return ApiResponse.success("用户创建成功", user);
    }
    
    @PutMapping("/{id}")
    public ApiResponse<UserResponseDTO> updateUser(
            @PathVariable Long id,
            @RequestBody UserCreateDTO dto) {
        log.info("更新用户: id={}", id);
        UserResponseDTO user = userService.updateUser(id, dto);
        return ApiResponse.success("用户更新成功", user);
    }
    
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteUser(@PathVariable Long id) {
        log.info("删除用户: id={}", id);
        userService.deleteUser(id);
        return ApiResponse.success("用户已禁用", null);
    }
}
