package com.itwizard.starter.modules.auth.service;

import com.itwizard.starter.modules.auth.entity.User;
import com.itwizard.starter.exception.ResourceNotFoundException;
import com.itwizard.starter.exception.UnauthorizedException;
import com.itwizard.starter.exception.ValidationException;
import com.itwizard.starter.modules.auth.dto.request.LoginRequestDto;
import com.itwizard.starter.modules.auth.dto.response.LoginResponseDto;
import com.itwizard.starter.modules.auth.dto.request.RegisterRequestDto;
import com.itwizard.starter.modules.auth.repository.UserRepository;
import com.itwizard.starter.modules.auth.mapper.AuthMapper;
import com.itwizard.starter.util.JwtUtil;
import com.itwizard.starter.util.TokenGenerateParam;
import com.itwizard.starter.modules.auth.dto.JwtPayload;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public User register(RegisterRequestDto request) {
        // Check if user already exists
        if (userRepository.findByUsername(request.getUsername()) != null) {
            throw new ValidationException("User already exists");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole("USER");
        user.setEnabled(true);

        return userRepository.save(user);
    }

    public LoginResponseDto login(LoginRequestDto request, TokenGenerateParam param) throws Exception {
        User user = userRepository.findByUsername(request.getUsername());

        if (user == null) {
            throw new ResourceNotFoundException("User not found");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new UnauthorizedException("Incorrect password");
        }

        if (!Boolean.TRUE.equals(user.getEnabled())) {
            throw new UnauthorizedException("User account is disabled");
        }

        JwtPayload jwtPayload = AuthMapper.toJwtPayload(user);

        String accessToken = jwtUtil.generateToken(jwtPayload);
        String refreshToken = jwtUtil.generateRefreshToken(user.getId(), param);

        return LoginResponseDto.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    public LoginResponseDto refreshNewAccessToken(
            String oldToken, TokenGenerateParam param) throws Exception {

        User user = this.jwtUtil.revokeRefreshToken(oldToken);

        JwtPayload jwtPayload = AuthMapper.toJwtPayload(user);

        String refreshToken = this.jwtUtil.generateRefreshToken(user.getId(), param);
        String accessToken = this.jwtUtil.generateToken(jwtPayload);

        return LoginResponseDto.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }
}
