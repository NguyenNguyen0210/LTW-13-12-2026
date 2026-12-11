package vn.iotstar.vd3;

import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

@Configuration
class OtpDeliveryConfig {
    @Bean
    @Profile("demo")
    OtpDelivery logDelivery() {
        var log = LoggerFactory.getLogger("demo.otp");
        return (email, purpose, code) -> log.info("OTP demo {} {} = {}", purpose, email, code);
    }

    @Bean
    @Profile("!demo")
    OtpDelivery smtpDelivery(JavaMailSender sender, @Value("${app.mail.from}") String from) {
        return (email, purpose, code) -> {
            var message = new SimpleMailMessage();
            message.setFrom(from);
            message.setTo(email);
            message.setSubject(purpose == OtpToken.Purpose.REGISTER ? "Xác nhận tài khoản" : "Đặt lại mật khẩu");
            message.setText("Mã OTP của bạn là " + code + ". Mã có hiệu lực trong 5 phút.");
            sender.send(message);
        };
    }
}
