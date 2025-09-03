package in.ac.trident.blc.main.service;

import java.io.IOException;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import in.ac.trident.blc.main.model.UserDetails;
import jakarta.servlet.http.HttpServletRequest;

public interface UserDetailsService {
	String registerUser(UserDetails userDetails, MultipartFile file, String baseURL);

	public Boolean verifyUser(String code);

	UserDetails getUserDetailsByCollegeEmail(String collegeMail);

	UserDetails getUserDetailsByEmail(String email);

	List<UserDetails> getAllStudents();

	List<UserDetails> getAllAdmins();

	Boolean changeStudentStatus(int id);

	Boolean changeStudentApproveStatus(int id);

	Boolean deleteStudent(int id);

	UserDetails getUserDetailsById(int id);

	UserDetails updateStudent(UserDetails userDetails, MultipartFile file);

	List<UserDetails> getAllStudentByAcademicYear(String academicYear);

	void saveAll(List<UserDetails> users);

	Page<UserDetails> getStudentsByRoleWithPagination(String role, int page, int size);

	Page<UserDetails> getInActiveStudentsByRoleWithPagination(String role, int page, int size);

	void updateUserProfile(UserDetails userDetails, MultipartFile file) throws IOException;

	Boolean updateProfilePassword(UserDetails userDetails, String password);

	Page<UserDetails> searchStudentsByNameOrRegNo(String trim, int page, int size);

	void generateAndSendForgotPasswordCode(String collegeEmail, HttpServletRequest request);

	boolean verifyForgotPasswordCode(String code);

	String resetPassword(String code, String newPassword);

}
