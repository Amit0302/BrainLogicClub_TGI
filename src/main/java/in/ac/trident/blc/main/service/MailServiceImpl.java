package in.ac.trident.blc.main.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;

@Service
public class MailServiceImpl implements MailService {

	@Qualifier("thankYouMailSender")
	@Autowired
	private JavaMailSender thankYouMailSender;

	@Qualifier("supportMailSender")
	@Autowired
	private JavaMailSender supportMailSender;

	@Override
	public void sendThankYouMail(String to, String subject, String body) {
		sendMail(thankYouMailSender, to, subject, body, "Brain Logic Club :)");
	}

	@Override
	public void sendSupportMail(String to, String subject, String body) {
		sendMail(supportMailSender, to, subject, body, "Support Team, Brain Logic Club");
	}

	private void sendMail(JavaMailSender mailSender, String to, String subject, String body, String senderName) {
		try {
			MimeMessage message = mailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(message, true);

			helper.setTo(to);
			helper.setSubject(subject);
			helper.setText(body, true);
			helper.setFrom(mailSender instanceof JavaMailSenderImpl ? ((JavaMailSenderImpl) mailSender).getUsername()
					: "noreply@example.com", senderName);

			mailSender.send(message);
		} catch (Exception e) {
			e.printStackTrace();
			throw new RuntimeException("Error sending email: " + e.getMessage());
		}
	}
}
