package scm.erp.auth.user.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ErpWebhookController {

    @PostMapping("/erp_webhook")
    public String webhook(@RequestBody(required = false) String payload) {

        System.out.println("Webhook triggered, payload:");
        System.out.println(payload);

        try {
            // 执行部署脚本
            Process process = Runtime.getRuntime().exec("/root/erp/deploy.sh");
        } catch (Exception e) {
            e.printStackTrace();
            return "error";
        }

        return "ok";
    }
}
