package com.lar.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

@Service
public class EmailService {

    @Value("${spring.mail.properties.mail.from}")
    private String remetente;


    @Autowired
    private JavaMailSender mailSender;

    public void enviar(String destinatario, String assunto, String corpo) {
        SimpleMailMessage message = new SimpleMailMessage();
       
		message.setFrom(remetente);
		message.setTo(destinatario);
        message.setSubject(assunto);
        message.setText(corpo);
        
		mailSender.send(message);
    }
}
