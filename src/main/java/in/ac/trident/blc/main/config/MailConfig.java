package in.ac.trident.blc.main.config;

import java.util.Properties;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

@Configuration
public class MailConfig {

	@Value("${app.mail.thankyou.username}")
	private String thankyouUsername;

	@Value("${app.mail.thankyou.password}")
	private String thankyouPassword;

	@Value("${app.mail.support.username}")
	private String supportUsername;

	@Value("${app.mail.support.password}")
	private String supportPassword;

	private Properties getMailProperties() {
		Properties props = new Properties();
		props.put("mail.smtp.auth", true);
		props.put("mail.smtp.starttls.enable", true);
		return props;
	}

	@Bean(name = "thankYouMailSender")
	JavaMailSender thankYouMailSender() {
		JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
		mailSender.setHost("smtp.gmail.com");
		mailSender.setPort(587);
		mailSender.setUsername(thankyouUsername);
		mailSender.setPassword(thankyouPassword);
		mailSender.setJavaMailProperties(getMailProperties());
		return mailSender;
	}

	@Bean(name = "supportMailSender")
	JavaMailSender supportMailSender() {
		JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
		mailSender.setHost("smtp.gmail.com");
		mailSender.setPort(587);
		mailSender.setUsername(supportUsername);
		mailSender.setPassword(supportPassword);
		mailSender.setJavaMailProperties(getMailProperties());
		return mailSender;
	}
}
