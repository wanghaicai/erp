package scm.erp.auth.user.domain;// 1. 在项目中执行以下代码生成合法BCrypt密文（密码123456）
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
public class PasswordGenerator {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);
        String validBcrypt = encoder.encode("123456");
        System.out.println("合法密文：" + validBcrypt);
        // 示例输出：$2a$12$Z8Z9X78766554433221100998877665544.abcdefghijklmnopqrstu
    }
}