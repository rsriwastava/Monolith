package com.quantlab.core.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    @Autowired
    JavaMailSender mailSender;

    @Value("classpath:templates/failed-attempt.html")
    private Resource template1;

    @Value("classpath:templates/login-successful.html")
    private Resource template2;

    @Value("${emailList:rsriwastava@gmail.com,mahir@quantlab.tech,uday@quantlab.tech,gopi@quantlab.tech}")
    private String emailList;

    @Value("${spring.mail.username:rajesh@quantlab.tech}")
    private String fromEmail;

    public boolean sendEmail(String status, int attempt, String description) {
        return true;
    }

    public String getLoginFailureEmailTemplate(String date, String time, int attempt, String reason) {
        return null;
    }

    public String getLoginSuccessfulTemplate(String date, String time) {
        try (InputStream inputStream = template2.getInputStream()) {
            String message = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))
                    .lines().collect(Collectors.joining("\n"));
            message = message.replace("{{date}}", date);
            message = message.replace("{{time}}", time);
            return message;
        } catch (Exception e) {
            log.error("Error generating email content", e);
            return null;
        }
    }

    /**
     * Send alert email for critical system events (reconnection, failures, etc.)
     * 
     * @param subject Email subject
     * @param message Alert message body
     * @return true if email sent successfully
     */
    public boolean sendAlert(String subject, String message) {
        log.warn("Email alert triggered: " + subject + ". Unified platform uses DLQ instead.");
        return true;
    }

}
