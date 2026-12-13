package com.pricewatchdog.backend.service;

import com.pricewatchdog.backend.dto.AuthResponse;
import com.pricewatchdog.backend.dto.LoginRequest;
import com.pricewatchdog.backend.dto.RegisterRequest;
import com.pricewatchdog.backend.exception.EmailAlreadyUsedException;
import com.pricewatchdog.backend.exception.InvalidCredentialsException;
import com.pricewatchdog.backend.model.User;
import com.pricewatchdog.backend.repository.UserRepository;
import com.pricewatchdog.backend.security.TokenService;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@Service
@Transactional()
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final TokenService tokenService;

    public void register(RegisterRequest req){

        if (userRepository.existsByEmail(req.email())){
            throw new EmailAlreadyUsedException();
        }

        User user = new User();
        user.setEmail(req.email());
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        userRepository.save(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest req){
        User user = userRepository.findByEmail(req.email())
                .orElseThrow(InvalidCredentialsException::new);

        if(!passwordEncoder.matches(req.password(), user.getPasswordHash())){
            throw new InvalidCredentialsException();
        }

        return new AuthResponse(tokenService.issue(user));
    }
}
