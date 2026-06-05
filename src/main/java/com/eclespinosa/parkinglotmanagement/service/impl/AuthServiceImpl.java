package com.eclespinosa.parkinglotmanagement.service.impl;

import com.eclespinosa.parkinglotmanagement.dto.LoginResponseDto;
import com.eclespinosa.parkinglotmanagement.dto.RegisterLoginRequestDto;
import com.eclespinosa.parkinglotmanagement.dto.ResponseDto;
import com.eclespinosa.parkinglotmanagement.entity.User;
import com.eclespinosa.parkinglotmanagement.exception.UsernameAlreadyExistsException;
import com.eclespinosa.parkinglotmanagement.repository.UserRepository;
import com.eclespinosa.parkinglotmanagement.security.JwtUtil;
import com.eclespinosa.parkinglotmanagement.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;

    @Autowired
    public AuthServiceImpl(PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, JwtUtil jwtUtil, UserRepository userRepository) {
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
    }

    @Override
    public ResponseDto register(RegisterLoginRequestDto registerRequestDto) {
        if (userRepository.existsById(registerRequestDto.getUsername())) {
            throw new UsernameAlreadyExistsException("username already exists");
        }
        User user = UserDtoToUser(registerRequestDto);
        String encodedPassword = passwordEncoder.encode(registerRequestDto.getPassword());
        user.setPassword(encodedPassword);
        userRepository.save(user);
        return new ResponseDto("Account successfully created.");
    }

    @Override
    public LoginResponseDto login(RegisterLoginRequestDto loginRequestDto) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequestDto.getUsername(), loginRequestDto.getPassword())
        );

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        assert userDetails != null;
        var jwt = jwtUtil.generateToken(userDetails);
        return new LoginResponseDto(jwt);
    }

    public static User UserDtoToUser(RegisterLoginRequestDto dto) {
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(dto.getPassword());
        return user;
    }
}
