package in.ac.trident.blc.main.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import in.ac.trident.blc.main.model.UserDetails;

public interface UserDetailsRepository extends JpaRepository<UserDetails, Integer> {

	UserDetails findByCollegeEmail(String collegeMail);

	UserDetails findByVerificationCode(String code);

	UserDetails findByForgotPasswordCode(String code);

	UserDetails findByEmail(String email);

	List<UserDetails> findByRole(String role);

	Page<UserDetails> findByRole(String role, Pageable pageable);

	Page<UserDetails> findByRoleAndIsActive(String role, boolean accountStatus, Pageable pageable);

	UserDetails findById(int id);

	List<UserDetails> findByAcademicYear(String academicYear);

	Page<UserDetails> findByRoleAndNameContainingIgnoreCaseOrRoleAndRegistrationNumberContainingIgnoreCase(String role1,
			String name, String role2, String regNo, Pageable pageable);

	@Query("SELECT u FROM UserDetails u WHERE " + "(:role IS NULL OR u.role = :role) AND "
			+ "(:academicYear IS NULL OR u.academicYear = :academicYear) AND "
			+ "(:branchAndSection IS NULL OR u.branchAndSection = :branchAndSection) AND "
			+ "(:fromDate IS NULL OR u.createdDate >= :fromDate) AND "
			+ "(:toDate IS NULL OR u.createdDate <= :toDate)")
	List<UserDetails> findFilteredUsers(@Param("role") String role, @Param("academicYear") String academicYear,
			@Param("branchAndSection") String branchAndSection, @Param("fromDate") LocalDate fromDate,
			@Param("toDate") LocalDate toDate, Sort sort);

}
