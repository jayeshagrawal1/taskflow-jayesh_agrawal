package com.taskflow.controller;

import com.taskflow.model.dto.AuthResponse;
import com.taskflow.model.dto.LoginRequest;
import com.taskflow.model.dto.RegisterRequest;
import com.taskflow.model.entity.User;
import com.taskflow.repository.UserRepository;
import com.taskflow.security.JwtUtils;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    UserRepository userRepository;

    @Autowired
    PasswordEncoder encoder;

    @Autowired
    JwtUtils jwtUtils;

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody RegisterRequest signUpRequest) {
        if (userRepository.existsByEmail(signUpRequest.getEmail())) {
            Map<String, Object> errorResp = new HashMap<>();
            errorResp.put("error", "validation failed");
            Map<String, String> fields = new HashMap<>();
            fields.put("email", "already in use");
            errorResp.put("fields", fields);
            return new ResponseEntity<>(errorResp, HttpStatus.BAD_REQUEST);
        }

        // Create new user's account
        User user = new User();
        user.setName(signUpRequest.getName());
        user.setEmail(signUpRequest.getEmail());
        user.setPassword(encoder.encode(signUpRequest.getPassword()));

        userRepository.save(user);

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(signUpRequest.getEmail(), signUpRequest.getPassword()));

        String jwt = jwtUtils.generateToken((UserDetails) authentication.getPrincipal(), user.getId());

        AuthResponse res = new AuthResponse(jwt, new AuthResponse.UserDto(user.getId(), user.getName(), user.getEmail()));
        return new ResponseEntity<>(res, HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        
        String jwt = jwtUtils.generateToken(userDetails, user.getId());

        AuthResponse res = new AuthResponse(jwt, new AuthResponse.UserDto(user.getId(), user.getName(), user.getEmail()));
        return ResponseEntity.ok(res);
    }
}
