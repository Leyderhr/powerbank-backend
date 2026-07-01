package com.dudu.powerbank.business.service.implementation;

import com.dudu.powerbank.protocol.utils.IpAddressUtil;
import com.dudu.powerbank.business.service.interfaces.IEmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.context.WebServerApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailServiceImpl implements IEmailService {

    @Value("${spring.mail.username}")
    private String fromEmail;

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;
    private final WebServerApplicationContext webServerAppContext;
    private final Environment environment;

    private String getBaseUrl() {
        List<String> apiAddresses = IpAddressUtil.getAPIAddressOfStartUp(webServerAppContext);
        if (apiAddresses != null && !apiAddresses.isEmpty()) {
            String baseUrl = apiAddresses.get(0);
            // Verificar si es HTTPS
            if (environment.getProperty("server.ssl.key-store") != null) {
                baseUrl = baseUrl.replace("http://", "https://");
            }
            return baseUrl;
        }
        return "http://localhost:9010/powerbank-protocol-v1";
    }

    private String getFrontendUrl() {
        String baseUrl = getBaseUrl();
        // Si es localhost, cambiar puerto a 3000
        if (baseUrl.contains("localhost") || baseUrl.contains("127.0.0.1")) {
            if (baseUrl.contains(":9010")) {
                return baseUrl.replace(":9010", ":3000");
            }
            return baseUrl.replaceFirst("(https?://[^:/]+)(:\\d+)?", "$1:3000");
        }
        // Para producción, mismo dominio sin puerto
        return baseUrl.replaceFirst(":\\d+", "");
    }

    @Async
    @Override
    public void sendPasswordResetEmail(String toEmail, String username, String token) {
        try {
            String baseUrl = getBaseUrl();
            String resetLink = baseUrl + "/business/auth/reset-password?token=" + token;
            log.debug("Password reset link generated: {}", resetLink);

            Context context = new Context();
            context.setVariable("username", username);
            context.setVariable("resetLink", resetLink);
            context.setVariable("supportEmail", fromEmail);
            context.setVariable("expirationMinutes", 30);

            String htmlContent = templateEngine.process("email/password-reset", context);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message,
                    MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
                    StandardCharsets.UTF_8.name());

            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Restablece tu contraseña - Dudu PowerBank");
            helper.setText(htmlContent, true);

            mailSender.send(message);
            log.info("Password reset email sent to: {}", toEmail);

        } catch (MessagingException e) {
            log.error("Failed to send password reset email to: {}", toEmail, e);
            throw new RuntimeException("Failed to send email", e);
        }
    }

    @Async
    @Override
    public void sendAccountActivationEmail(String toEmail, String username, String activationLink) {
        try {
            Context context = new Context();
            context.setVariable("username", username);
            context.setVariable("activationLink", activationLink);
            context.setVariable("supportEmail", fromEmail);

            String htmlContent = templateEngine.process("email/account-activation", context);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Activa tu cuenta - Dudu PowerBank");
            helper.setText(htmlContent, true);

            mailSender.send(message);
            log.info("Account activation email sent to: {}", toEmail);

        } catch (MessagingException e) {
            log.error("Failed to send activation email to: {}", toEmail, e);
        }
    }

    @Async
    @Override
    public void sendWelcomeEmail(String toEmail, String username) {
        try {
            String frontendUrl = getFrontendUrl();
            log.debug("Welcome email frontend URL: {}", frontendUrl);

            Context context = new Context();
            context.setVariable("username", username);
            context.setVariable("frontendUrl", frontendUrl);
            context.setVariable("supportEmail", fromEmail);

            String htmlContent = templateEngine.process("email/welcome", context);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("¡Bienvenido a Dudu PowerBank!");
            helper.setText(htmlContent, true);

            mailSender.send(message);
            log.info("Welcome email sent to: {}", toEmail);

        } catch (MessagingException e) {
            log.error("Failed to send welcome email to: {} \n", toEmail, e);
        }
    }
}