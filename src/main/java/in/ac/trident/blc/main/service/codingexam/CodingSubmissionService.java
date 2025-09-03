package in.ac.trident.blc.main.service.codingexam;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import in.ac.trident.blc.main.model.UserDetails;
import in.ac.trident.blc.main.model.codingexam.CodeSaveRequestDTO;
import in.ac.trident.blc.main.model.codingexam.CodingExam;
import in.ac.trident.blc.main.model.codingexam.CodingQuestion;
import in.ac.trident.blc.main.model.codingexam.CodingSubmission;

public interface CodingSubmissionService {
	void saveSubmission(CodingSubmission submission);

	void saveAndFlushSubmission(CodingSubmission submission);

	List<CodingSubmission> getSubmissionsByStudent(UserDetails student);

	List<CodingSubmission> getSubmissionsByQuestion(CodingQuestion question);

	CodingSubmission getSubmissionByStudentAndExamAndQuestion(UserDetails student, CodingExam exam,
			CodingQuestion question);

	void saveProgress(UserDetails student, CodeSaveRequestDTO dto);

	List<CodingExam> findExamsAttendedByStudent(UserDetails student);

	Page<CodingExam> findPaginatedAttendedExams(UserDetails student, Pageable pageable);

	List<CodingSubmission> findSubmissionsByStudentAndExam(UserDetails student, CodingExam exam);

	CodingSubmission getSubmissionById(Long submissionId);

	CodingSubmission getFreshSubmissionById(Long submissionId);

	Optional<CodingSubmission> findById(Long submissionId);

}
