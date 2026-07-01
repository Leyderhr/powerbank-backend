package com.dudu.powerbank.business.service.interfaces;



public interface IEmailService {

    void sendPasswordResetEmail(String toEmail, String username, String token);

    void sendAccountActivationEmail(String toEmail, String username, String activationLink);

    void sendWelcomeEmail(String toEmail, String username);
}

