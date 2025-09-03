package in.ac.trident.blc.main.repository.codingexam;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import in.ac.trident.blc.main.model.UserDetails;
import in.ac.trident.blc.main.model.codingexam.CodingExam;
import in.ac.trident.blc.main.model.codingexam.CodingQuestion;
import in.ac.trident.blc.main.model.codingexam.CodingSubmission;
import in.ac.trident.blc.main.model.codingexam.LeaderboardEntryDTO;

public interface CodingSubmissionRepository extends JpaRepository<CodingSubmission, Long> {
	List<CodingSubmission> findByStudent(UserDetails student);

	List<CodingSubmission> findByQuestion(CodingQuestion question);

	CodingSubmission findByStudentAndQuestion(UserDetails student, CodingQuestion question);

	CodingSubmission findByStudentAndExamAndQuestion(UserDetails student, CodingExam exam, CodingQuestion question);

	List<CodingSubmission> findByStudentAndExam(UserDetails student, CodingExam exam);

	@Query("SELECT s.exam FROM CodingSubmission s WHERE s.student = :student GROUP BY s.exam ORDER BY MAX(s.submittedAt) DESC")
	Page<CodingExam> findAttendedExamsByStudent(@Param("student") UserDetails student, Pageable pageable);

	@Query("SELECT new in.ac.trident.blc.main.model.codingexam.LeaderboardEntryDTO(s.student.name, s.student.registrationNumber, SUM(s.marksObtained)) "
			+ "FROM CodingSubmission s " + "WHERE s.exam.id = :examId "
			+ "GROUP BY s.student.id, s.student.name, s.student.registrationNumber "
			+ "ORDER BY SUM(s.marksObtained) DESC")
	List<LeaderboardEntryDTO> findLeaderboardByExamId(@Param("examId") Long examId, Pageable pageable);

}
