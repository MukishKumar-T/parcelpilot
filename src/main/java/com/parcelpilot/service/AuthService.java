package com.parcelpilot.service;

import com.parcelpilot.dto.Dtos.*;
import com.parcelpilot.entity.Employee;
import com.parcelpilot.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.time.Duration;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final EmployeeRepository employees;
    private final PasswordEncoder encoder;
    private final JwtEncoder jwtEncoder;

    public Token login(Login r) {
        Employee e = employees.findByEmpNo(r.empNo())
                .filter(x -> encoder.matches(r.password(), x.getPassword()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid login"));
        Instant now = Instant.now();
        var claims = JwtClaimsSet.builder()
                .subject(e.getId().toString())
                .claim("role", e.getRole().name())
                .issuedAt(now)
                .expiresAt(now.plus(Duration.ofHours(8)))
                .build();
        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new Token(token, e.getRole());
    }
}