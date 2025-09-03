package in.ac.trident.blc.main.service.codingexam;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import in.ac.trident.blc.main.model.UserDetails;
import in.ac.trident.blc.main.model.codingexam.CodeSaveRequestDTO;
import in.ac.trident.blc.main.model.codingexam.CodingExam;
import in.ac.trident.blc.main.model.codingexam.CodingQuestion;
import in.ac.trident.blc.main.model.codingexam.CodingSubmission;
import in.ac.trident.blc.main.model.codingexam.CodingTestCase;
import in.ac.trident.blc.main.repository.codingexam.CodingQuestionRepository;
import in.ac.trident.blc.main.repository.codingexam.CodingSubmissionRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Service
public class CodingSubmissionServiceImpl implements CodingSubmissionService {

	@Autowired
	private CodingSubmissionRepository submissionRepository;
	@Autowired
	private CodingQuestionRepository questionRepository;
	@Autowired
	private CodingTestCaseService testCaseService;

	@PersistenceContext
	private EntityManager entityManager;

	@Override
	public void saveSubmission(CodingSubmission submission) {
		submissionRepository.save(submission);
	}

	@Override
	@Transactional
	public void saveAndFlushSubmission(CodingSubmission submission) {
		submissionRepository.saveAndFlush(submission);
	}

	@Override
	public List<CodingSubmission> getSubmissionsByStudent(UserDetails student) {
		return submissionRepository.findByStudent(student);
	}

	@Override
	public List<CodingSubmission> getSubmissionsByQuestion(CodingQuestion question) {
		return submissionRepository.findByQuestion(question);
	}

	@Override
	public CodingSubmission getSubmissionByStudentAndExamAndQuestion(UserDetails student, CodingExam exam,
			CodingQuestion question) {
		return submissionRepository.findByStudentAndExamAndQuestion(student, exam, question);
	}

	@Override
	public void saveProgress(UserDetails student, CodeSaveRequestDTO dto) {

		CodingQuestion question = questionRepository.findById(dto.getQuestionId()).orElse(null);
		if (question == null) {

			return;
		}

		CodingSubmission submission = getSubmissionByStudentAndExamAndQuestion(student, question.getExam(), question);

		if (submission == null) {
			submission = new CodingSubmission();
			submission.setStudent(student);
			submission.setQuestion(question);
			submission.setExam(question.getExam());
			submission.setLanguage(dto.getLanguage());
			submission.setCode(dto.getCode());
			submission.setResultStatus("IN_PROGRESS");
			List<CodingTestCase> testCases = testCaseService.getTestCasesByQuestionId(question.getId());
			submission.setTotalCases(testCases.size());
			submission.setTotalMark(testCases.size() * 10);
			submission.setMarksObtained(0);
		} else {
			submission.setCode(dto.getCode());

		}

		submission.setSubmittedAt(LocalDateTime.now());

		submissionRepository.save(submission);
	}

	@Override
	public List<CodingExam> findExamsAttendedByStudent(UserDetails student) {

		List<CodingSubmission> submissions = submissionRepository.findByStudent(student);

		return submissions.stream().map(CodingSubmission::getExam).distinct().collect(Collectors.toList());
	}

	@Override
	public Page<CodingExam> findPaginatedAttendedExams(UserDetails student, Pageable pageable) {
		return submissionRepository.findAttendedExamsByStudent(student, pageable);
	}

	@Override
	public List<CodingSubmission> findSubmissionsByStudentAndExam(UserDetails student, CodingExam exam) {

		return submissionRepository.findByStudentAndExam(student, exam);
	}

	@Override
	public CodingSubmission getSubmissionById(Long submissionId) {

		entityManager.clear();
		return submissionRepository.findById(submissionId).orElse(null);
	}

	@Override
	@Transactional
	public CodingSubmission getFreshSubmissionById(Long submissionId) {
		entityManager.clear();
		return submissionRepository.findById(submissionId).orElse(null);
	}

	@Override
	public Optional<CodingSubmission> findById(Long submissionId) {

		return submissionRepository.findById(submissionId);
	}

}
