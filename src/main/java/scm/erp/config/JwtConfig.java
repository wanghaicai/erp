package scm.erp.config;

import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

/**
 * JWT 配置
 */
@Configuration
public class JwtConfig {
    // JWT 密钥（生产环境配置在nacos/环境变量）
    @Value("${jwt.secret:scm-erp-secret-key-32bytes-1234567890}")
    private String jwtSecret;

    // JWT 过期时间（分钟）
    @Value("${jwt.expire:120}")
    private Long jwtExpire;

    /**
     * 获取JWT签名密钥
     */
    @Bean
    public SecretKey jwtSecretKey() {
        byte[] keyBytes = jwtSecret.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) { // 256位 = 32字节
            throw new IllegalArgumentException("JWT密钥长度必须至少32字节（256位），当前：" + keyBytes.length);
        }
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * 获取JWT过期时间（毫秒）
     */
    public Long getJwtExpireMs() {
        return jwtExpire * 60 * 1000L;
    }
}