package scm.erp.auth.user.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import io.jsonwebtoken.Jwts;
import scm.erp.config.JwtConfig;
import java.util.Date;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtConfig jwtConfig;

    public String login(String username, String password) {
        // 1. 执行认证（校验用户名密码）
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password)
        );

        // 2. 认证通过后生成Token
        return Jwts.builder()
                .subject(username)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + jwtConfig.getJwtExpireMs()))
                .signWith(jwtConfig.jwtSecretKey())
                .compact();
    }
}