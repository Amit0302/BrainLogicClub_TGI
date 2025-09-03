package in.ac.trident.blc.main.service;

public interface MailService {
	void sendThankYouMail(String to, String subject, String body);

	void sendSupportMail(String to, String subject, String body);
}
