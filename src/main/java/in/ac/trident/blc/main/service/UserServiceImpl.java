package in.ac.trident.blc.main.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import in.ac.trident.blc.main.model.UserDetails;
import in.ac.trident.blc.main.repository.UserDetailsRepository;

@Service
public class UserServiceImpl implements UserService {

	@Autowired
	private UserDetailsRepository userDetailsRepository;

	@Override
	public List<UserDetails> getFilteredUsers(String role, String academicYear, String branchAndSection,
			LocalDate fromDate, LocalDate toDate, Sort sort) {
		return userDetailsRepository.findFilteredUsers((role != null && !role.isBlank()) ? role : null,
				(academicYear != null && !academicYear.isBlank()) ? academicYear : null,
				(branchAndSection != null && !branchAndSection.isBlank()) ? branchAndSection : null, fromDate, toDate,
				sort);
	}
}
