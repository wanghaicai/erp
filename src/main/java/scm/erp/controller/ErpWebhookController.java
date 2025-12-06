package scm.erp.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

@RestController
public class ErpWebhookController {

    // 配置WebHook密钥（与仓库配置一致）
    @Value("${webhook.secret:your_webhook_secret}")
    private String webhookSecret;

    @PostMapping("/erp_webhook")
    public String webhook(@RequestBody(required = false) String payload,
                          @RequestHeader(value = "X-Signature", required = false) String signature) {

        // 1. 签名验证（以GitLab为例，其他仓库调整验证逻辑）
        if (!verifySignature(payload, signature)) {
            return "error: invalid signature";
        }

        System.out.println("Webhook triggered, payload:");
        System.out.println(payload);

        // 2. 异步执行部署脚本，避免接口超时
        new Thread(() -> {
            try {
                Process process = Runtime.getRuntime().exec("/root/erp/deploy.sh");
                // 读取脚本执行输出
                BufferedReader inputReader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8));
                BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream(), StandardCharsets.UTF_8));
                String line;
                while ((line = inputReader.readLine()) != null) {
                    System.out.println("Deploy script output: " + line);
                }
                while ((line = errorReader.readLine()) != null) {
                    System.err.println("Deploy script error: " + line);
                }
                // 等待脚本执行完成
                int exitCode = process.waitFor();
                System.out.println("Deploy script exit code: " + exitCode);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();

        return "ok";
    }

    // 签名验证方法（示例：GitLab HMAC SHA256验证）
    private boolean verifySignature(String payload, String signature) {
        if (payload == null || signature == null || webhookSecret == null) {
            return false;
        }
        try {
            // 构建签名
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest((webhookSecret + payload).getBytes(StandardCharsets.UTF_8));
            String expectedSignature = "sha256=" + Base64.getEncoder().encodeToString(hash);
            // 比较签名（防时序攻击）
            return MessageDigest.isEqual(expectedSignature.getBytes(), signature.getBytes());
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}