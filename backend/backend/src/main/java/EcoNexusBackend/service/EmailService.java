package EcoNexusBackend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendOtpEmail(String toEmail, String otp) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("nahid1332020@gmail.com");
        message.setTo(toEmail);
        message.setSubject("EcoKnot - Password Reset Verification Code");
        message.setText("Hello,\n\nYour 6-digit OTP for password reset is: " + otp + "\n\nThis code will expire in 5 minutes.\nIf you did not request this, please ignore this email.\n\nThank you,\nEcoKnot Team");

        mailSender.send(message);
    }
}
