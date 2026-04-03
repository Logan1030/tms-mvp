package com.tms.controller;

import com.tms.dto.ApiResponse;
import com.tms.dto.UserLoginDTO;
import com.tms.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AuthController {
    
    private final UserService userService;
    
    @PostMapping("/login")
    public ApiResponse<Map<String, String>> login(@Valid @RequestBody UserLoginDTO dto) {
        log.info("登录请求: username={}", dto.getUsername());
        String token = userService.login(dto.getUsername(), dto.getPassword());
        
        Map<String, String> result = new HashMap<>();
        result.put("token", token);
        return ApiResponse.success("登录成功", result);
    }
    
    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        log.info("用户登出");
        return ApiResponse.success("登出成功", null);
    }
}
