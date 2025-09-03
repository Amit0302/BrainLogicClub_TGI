package in.ac.trident.blc.main.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Sort;

import in.ac.trident.blc.main.model.UserDetails;

public interface UserService {
	List<UserDetails> getFilteredUsers(String role, String academicYear, String branchAndSection, LocalDate fromDate,
			LocalDate toDate, Sort sort);
}