package in.ac.trident.blc.main.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.web.multipart.MultipartFile;

import in.ac.trident.blc.main.model.UserDetails;
import in.ac.trident.blc.main.repository.UserDetailsRepository;
import jakarta.servlet.http.HttpServletRequest;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {
	@Autowired
	private UserDetailsRepository userDetailsRepository;
	@Autowired
	private PasswordEncoder passwordEncoder;
	@Autowired
	private MailService mailService;

	@Value("${file.upload-dir}")
	private String uploadDir;

	@Override
	public String registerUser(UserDetails userDetails, MultipartFile file, String baseURL) {
		try {

			UserDetails existUser = userDetailsRepository.findByCollegeEmail(userDetails.getCollegeEmail());
			if (existUser != null)
				return "User Already Exists";

			cleanUserDetails(userDetails);
			userDetails.setPassword(passwordEncoder.encode(userDetails.getPassword().trim()));
			userDetails.setIsEnable(true);
			userDetails.setIsActive(false);

			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
			String formattedDate = LocalDate.now().format(formatter);
			userDetails.setCreatedDate(formattedDate);

			String imageName = file.isEmpty() ? "default.jpg" : file.getOriginalFilename();
			userDetails.setProfileImage(imageName);

			userDetails.setAccountStatus("Unverified");
			userDetails.setVerificationCode(UUID.randomUUID().toString());

			UserDetails savedUser = userDetailsRepository.save(userDetails);
			if (savedUser == null)
				return "User Registration Failed";

			if (!file.isEmpty()) {
				try {
					Path profileImageUploadPath = Paths.get(uploadDir, "profile_image");

					if (!Files.exists(profileImageUploadPath)) {
						Files.createDirectories(profileImageUploadPath);
					}

					Path savePath = profileImageUploadPath.resolve(file.getOriginalFilename());
					Files.copy(file.getInputStream(), savePath, StandardCopyOption.REPLACE_EXISTING);
				} catch (IOException e) {
					e.printStackTrace();
					return "User saved but image upload failed";
				}
			}

			String[] nameParts = userDetails.getName().trim().split("\\s+");
			String userName = nameParts.length >= 2 ? nameParts[0] + " " + nameParts[1] : nameParts[0];

			String verificationLink = baseURL + "/verify-account?code=" + userDetails.getVerificationCode();

			String htmlBody = "";
			Resource resource = new ClassPathResource("templates/email/thankyou.html");
			try (InputStream inputStream = resource.getInputStream()) {
				String rawHtml = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);

				htmlBody = rawHtml.replace("[USER_NAME]", userName).replace("[VERIFICATION_LINK]", verificationLink);
			} catch (IOException e) {
				e.printStackTrace();
				return "User registered, but failed to load email template.";
			}

			mailService.sendThankYouMail(userDetails.getCollegeEmail(), "Welcome to Brain Logic Club!", htmlBody);

			return "success";

		} catch (Exception ex) {
			ex.printStackTrace();
			return "Something went wrong: " + ex.getMessage();
		}
	}

	public Boolean verifyUser(String code) {
		UserDetails user = userDetailsRepository.findByVerificationCode(code);
		if (user != null && "Unverified".equalsIgnoreCase(user.getAccountStatus())) {
			user.setAccountStatus("Verified");
			user.setVerificationCode(null);
			userDetailsRepository.save(user);
			return true;
		}
		return false;
	}

	private void cleanUserDetails(UserDetails user) {
		user.setName(user.getName().trim());
		user.setEmail(user.getEmail().trim());
		user.setCollegeEmail(user.getCollegeEmail().trim());
		user.setRegistrationNumber(user.getRegistrationNumber().trim());
		user.setBranchAndSection(cleanBranch(user.getBranchAndSection()));
		user.setContactNumber(user.getContactNumber().trim());
		user.setWhatsappNumber(user.getWhatsappNumber().trim());
		user.setBio(user.getBio().trim());
	}

	private String cleanBranch(String branch) {
		if (branch == null)
			return "";
		branch = branch.replace("Other,", "").trim();
		return branch.replace(",", "").trim();
	}

	@Override
	public UserDetails getUserDetailsByCollegeEmail(String collegeMail) {

		return userDetailsRepository.findByCollegeEmail(collegeMail);
	}

	@Override
	public UserDetails getUserDetailsByEmail(String email) {

		return userDetailsRepository.findByEmail(email);
	}

	@Override
	public Page<UserDetails> getStudentsByRoleWithPagination(String role, int page, int size) {
		Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
		return userDetailsRepository.findByRole(role, pageable);
	}

	@Override
	public Page<UserDetails> getInActiveStudentsByRoleWithPagination(String role, int page, int size) {
		Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
		return userDetailsRepository.findByRoleAndIsActive(role, false, pageable);
	}

	@Override
	public List<UserDetails> getAllAdmins() {
		return userDetailsRepository.findByRole("ROLE_ADMIN");
	}

	public Page<UserDetails> searchStudentsByNameOrRegNo(String det, int page, int size) {
		Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
		return userDetailsRepository
				.findByRoleAndNameContainingIgnoreCaseOrRoleAndRegistrationNumberContainingIgnoreCase("ROLE_STUDENT",
						det, "ROLE_STUDENT", det, pageable);
	}

	@Override
	public Boolean changeStudentStatus(int id) {
		UserDetails user = userDetailsRepository.findById(id);
		if (!ObjectUtils.isEmpty(user)) {
			if (user.getIsEnable()) {
				user.setIsEnable(false);
			} else {
				user.setIsEnable(true);
			}
			userDetailsRepository.save(user);
			return true;
		}

		return false;
	}

	@Override
	public Boolean changeStudentApproveStatus(int id) {
		UserDetails user = userDetailsRepository.findById(id);
		if (!ObjectUtils.isEmpty(user)) {
			if (user.getIsActive()) {
				user.setIsActive(false);
			} else {
				user.setIsActive(true);
			}
			userDetailsRepository.save(user);
			return true;
		}

		return false;
	}

	@Override
	public Boolean deleteStudent(int id) {
		try {
			userDetailsRepository.deleteById(id);
			return true;
		} catch (Exception e) {

			return false;
		}

	}

	@Override
	public UserDetails getUserDetailsById(int id) {
		return userDetailsRepository.findById(id);
	}

	@Override
	public UserDetails updateStudent(UserDetails userDetails, MultipartFile file) {
		UserDetails existingStudent = userDetailsRepository.findById(userDetails.getId()).orElse(null);
		if (existingStudent == null) {
			return null;
		}
		existingStudent.setName(userDetails.getName());
		existingStudent.setEmail(userDetails.getEmail());
		existingStudent.setCollegeEmail(userDetails.getCollegeEmail());
		existingStudent.setRegistrationNumber(userDetails.getRegistrationNumber());
		existingStudent.setAcademicYear(userDetails.getAcademicYear());
		existingStudent.setBranchAndSection(userDetails.getBranchAndSection());
		existingStudent.setCurrentYear(userDetails.getCurrentYear());
		existingStudent.setContactNumber(userDetails.getContactNumber());
		existingStudent.setWhatsappNumber(userDetails.getWhatsappNumber());
		existingStudent.setBio(userDetails.getBio());
		existingStudent.setRole(userDetails.getRole());

		if (!file.isEmpty()) {

			String fileName = file.getOriginalFilename();
			existingStudent.setProfileImage(fileName);
			try {
				Path profileImageUploadPath = Paths.get(uploadDir, "profile_image");

				if (!Files.exists(profileImageUploadPath)) {
					Files.createDirectories(profileImageUploadPath);
				}

				Path savePath = profileImageUploadPath.resolve(fileName);
				Files.copy(file.getInputStream(), savePath, StandardCopyOption.REPLACE_EXISTING);
			} catch (IOException e) {
				e.printStackTrace();
				return null;
			}
		}
		cleanUserDetails(existingStudent);
		return userDetailsRepository.save(existingStudent);
	}

	@Override
	public List<UserDetails> getAllStudentByAcademicYear(String academicYear) {

		return userDetailsRepository.findByAcademicYear(academicYear);
	}

	@Override
	public void saveAll(List<UserDetails> users) {
		userDetailsRepository.saveAll(users);

	}

	@Override
	public void updateUserProfile(UserDetails userDetails, MultipartFile file) throws IOException {
		UserDetails existingUser = userDetailsRepository.findById(userDetails.getId())
				.orElseThrow(() -> new RuntimeException("User not found"));

		existingUser.setBio(userDetails.getBio().trim());

		if (!file.isEmpty()) {
			String imageName = file.getOriginalFilename();
			Path profileImageUploadPath = Paths.get(uploadDir, "profile_image");

			if (!Files.exists(profileImageUploadPath)) {
				Files.createDirectories(profileImageUploadPath);
			}

			Path savePath = profileImageUploadPath.resolve(imageName);
			Files.write(savePath, file.getBytes());

			existingUser.setProfileImage(imageName);
		}

		userDetailsRepository.save(existingUser);
	}

	@Override
	public Boolean updateProfilePassword(UserDetails userDetails, String password) {
		if (userDetails != null && password != null && !password.trim().isEmpty()) {
			String encodedPassword = passwordEncoder.encode(password.trim());
			userDetails.setPassword(encodedPassword);
			userDetailsRepository.save(userDetails);
			return true;
		}
		return false;
	}

	@Override
	public List<UserDetails> getAllStudents() {

		return null;
	}

	@Override
	public void generateAndSendForgotPasswordCode(String collegeEmail, HttpServletRequest request) {
		UserDetails user = userDetailsRepository.findByCollegeEmail(collegeEmail);
		if (user == null) {
			throw new RuntimeException("Invalid college email.");
		}

		// Generate reset code
		String code = UUID.randomUUID().toString();
		user.setForgotPasswordCode(code);
		userDetailsRepository.save(user);

		// Build reset link
		String siteURL = request.getRequestURL().toString().replace(request.getServletPath(), "");
		String resetLink = siteURL + "/forgot-password?code=" + code;

		// Load email template safely
		Resource resource = new ClassPathResource("templates/email/forgotPasswordTemp.html");
		String htmlBody;
		try (InputStream inputStream = resource.getInputStream()) {
			String template = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);

			// Extract first two words of name
			String[] nameParts = user.getName().trim().split("\\s+");
			String userName = nameParts.length >= 2 ? nameParts[0] + " " + nameParts[1] : nameParts[0];

			// Replace placeholders
			htmlBody = template.replace("[USER_NAME]", userName).replace("[RESET_LINK]", resetLink);

		} catch (IOException e) {
			throw new RuntimeException("Email template loading failed", e);
		}

		// Send mail
		mailService.sendSupportMail(collegeEmail, "Reset Your Password", htmlBody);
	}

	@Override
	public boolean verifyForgotPasswordCode(String code) {
		UserDetails user = userDetailsRepository.findByForgotPasswordCode(code);
		return user != null;
	}

	@Override
	public String resetPassword(String code, String newPassword) {
		UserDetails user = userDetailsRepository.findByForgotPasswordCode(code);
		if (user == null)
			return "Invalid or expired link.";

		user.setPassword(passwordEncoder.encode(newPassword.trim()));
		user.setForgotPasswordCode(null);
		userDetailsRepository.save(user);
		return "success";
	}

}
