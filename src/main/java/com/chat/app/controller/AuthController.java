package com.chat.app.controller;

import com.chat.app.dto.AuthRequest;
import com.chat.app.dto.UserCreateDto;
import com.chat.app.dto.UserResponseDto;
import com.chat.app.service.UserService;
import com.chat.app.util.JwtUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@Slf4j
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager am;

    private final JwtUtils jwtUtils;

    private final UserService userService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest req) {
        Authentication auth = am.authenticate(
                new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword()));
        String token = jwtUtils.generateJwtToken(auth);
        return ResponseEntity.ok(Map.of("token", token));
    }

    @PostMapping("/signup")
    public ResponseEntity<UserResponseDto> signUpUser(@Valid @RequestBody UserCreateDto createDto) {
        log.info("Creating user with username: {}", createDto.getUsername());
        UserResponseDto user = userService.createUser(createDto);
        return new ResponseEntity<>(user, HttpStatus.CREATED);
    }
}
