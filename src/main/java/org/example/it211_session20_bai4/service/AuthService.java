package org.example.it211_session20_bai4.service;

import lombok.RequiredArgsConstructor;
import org.example.it211_session20_bai4.mdel.entity.Student;
import org.example.it211_session20_bai4.mdel.entity.StudentToken;
import org.example.it211_session20_bai4.repository.StudentRepository;
import org.example.it211_session20_bai4.repository.StudentTokenRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final StudentRepository studentRepository;
    private final StudentTokenRepository tokenRepository;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public Map<String, String> login(String email, String password) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, password));
        Student student = studentRepository.findByEmail(email).orElseThrow();

        String accessToken = jwtService.generateToken(student);
        String refreshToken = jwtService.generateRefreshToken(student);

        revokeAllUserTokens(student);

        StudentToken studentToken = new StudentToken();
        studentToken.setStudent(student);
        studentToken.setAccessToken(accessToken);
        studentToken.setRefreshToken(refreshToken);
        studentToken.setRevoked(false);
        studentToken.setExpired(false);
        tokenRepository.save(studentToken);

        return Map.of("accessToken", accessToken, "refreshToken", refreshToken);
    }

    public Map<String, String> refresh(String refreshToken) {
        String email = jwtService.extractUsername(refreshToken);
        Student student = studentRepository.findByEmail(email).orElseThrow();

        boolean isValidDb = tokenRepository.findByRefreshToken(refreshToken)
                .map(t -> !t.isRevoked() && !t.isExpired())
                .orElse(false);

        if (jwtService.isTokenValid(refreshToken, student) && isValidDb) {
            String newAccessToken = jwtService.generateToken(student);

            StudentToken studentToken = tokenRepository.findByRefreshToken(refreshToken)
                    .orElseThrow(() -> new RuntimeException("Token not found in DB"));
            studentToken.setAccessToken(newAccessToken);
            tokenRepository.save(studentToken);

            return Map.of("accessToken", newAccessToken, "refreshToken", refreshToken);
        }
        throw new RuntimeException("Invalid refresh token");
    }

    public void logout(String accessToken) {
        StudentToken session = tokenRepository.findByAccessToken(accessToken).orElse(null);
        if (session != null) {
            Student student = session.getStudent();
            List<StudentToken> validTokens = tokenRepository.findAllValidTokensByStudent(student.getId());

            // Sử dụng Stream API lặp qua để cập nhật cờ
            validTokens.stream().forEach(t -> {
                t.setRevoked(true);
                t.setExpired(true);
            });
            tokenRepository.saveAll(validTokens);
            SecurityContextHolder.clearContext();
        }
    }

    private void revokeAllUserTokens(Student student) {
        List<StudentToken> validTokens = tokenRepository.findAllValidTokensByStudent(student.getId());
        if (validTokens.isEmpty()) return;
        validTokens.stream().forEach(t -> {
            t.setRevoked(true);
            t.setExpired(true);
        });
        tokenRepository.saveAll(validTokens);
    }
}