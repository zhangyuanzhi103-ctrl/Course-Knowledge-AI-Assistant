package com.example.aiqa.controller;

import com.example.aiqa.common.Result;
import com.example.aiqa.dto.LoginRequest;
import com.example.aiqa.dto.LoginResponse;
import com.example.aiqa.security.JwtTokenService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class AuthController {

    private final UserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;

    public AuthController(UserDetailsService userDetailsService, PasswordEncoder passwordEncoder, JwtTokenService jwtTokenService) {
        this.userDetailsService = userDetailsService;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenService = jwtTokenService;
    }

    @PostMapping("/auth/login")
    public Result<LoginResponse> login(@RequestBody LoginRequest request) {
        if (request == null || !StringUtils.hasText(request.getUsername()) || !StringUtils.hasText(request.getPassword())) {
            return Result.error("用户名或密码不能为空");
        }

        try {
            UserDetails userDetails = userDetailsService.loadUserByUsername(request.getUsername());
            if (!passwordEncoder.matches(request.getPassword(), userDetails.getPassword())) {
                return Result.error("用户名或密码错误");
            }

            String token = jwtTokenService.generateToken(userDetails);
            return Result.success(new LoginResponse(
                    token,
                    "Bearer",
                    jwtTokenService.extractExpiresAt(token),
                    userDetails.getUsername()
            ));
        } catch (UsernameNotFoundException e) {
            return Result.error("用户名或密码错误");
        }
    }

    @GetMapping("/auth/me")
    public Result<Map<String, Object>> currentUser(Authentication authentication) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("authenticated", authentication != null && authentication.isAuthenticated());
        data.put("username", authentication == null ? null : authentication.getName());
        return Result.success(data);
    }
}
