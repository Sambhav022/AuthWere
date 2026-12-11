package com.sambhav.authsystem.service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
@Service public class MailService {
 private final JavaMailSender sender; private final String from; private final String host;
 public MailService(JavaMailSender sender,@Value("${app.mail.from}") String from,@Value("${spring.mail.host:}") String host){this.sender=sender;this.from=from;this.host=host;}
 public void sendOtp(String to,String otp){if(host==null||host.isBlank()){System.out.println("Authentication OTP for "+to+": "+otp);return;} SimpleMailMessage m=new SimpleMailMessage();m.setFrom(from);m.setTo(to);m.setSubject("Your verification code");m.setText("Your verification code is "+otp+". It expires in 10 minutes.");sender.send(m);}
}
