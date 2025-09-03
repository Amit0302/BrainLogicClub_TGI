package in.ac.trident.blc.main.service.mcqexam;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import in.ac.trident.blc.main.mcq.view.McqResultView;
import in.ac.trident.blc.main.model.UserDetails;
import in.ac.trident.blc.main.model.mcqexam.McqExam;
import in.ac.trident.blc.main.model.mcqexam.McqExamSubmission;
import in.ac.trident.blc.main.model.mcqexam.McqQuestion;
import in.ac.trident.blc.main.repository.UserDetailsRepository;
import in.ac.trident.blc.main.repository.mcqexam.McqExamRepository;
import in.ac.trident.blc.main.repository.mcqexam.McqExamSubmissionRepository;
import in.ac.trident.blc.main.repository.mcqexam.McqQuestionRepository;

@Service
public class McqExamSubmissionServiceImpl implements McqExamSubmissionService {

	@Autowired
	private McqExamSubmissionRepository submissionRepository;

	@Autowired
	private McqExamRepository examRepository;

	@Autowired
	private UserDetailsRepository userDetailsRepo;

	@Autowired
	private McqQuestionRepository questionRepository;

	@Override
	public McqExamSubmission startExam(Long examId, Integer studentId) {
		Optional<McqExamSubmission> existingSubmission = submissionRepository.findByStudentIdAndExamId(studentId,
				examId);

		if (existingSubmission.isPresent()) {
			return existingSubmission.get();
		} else {
			McqExam exam = examRepository.findById(examId).orElse(null);
			UserDetails student = userDetailsRepo.findById(studentId).get();

			if (exam == null || student == null) {
				return null;
			}

			List<Long> questionIds = questionRepository.findIdsByExamId(examId);

			Collections.shuffle(questionIds);

			McqExamSubmission newSubmission = new McqExamSubmission();
			newSubmission.setExam(exam);
			newSubmission.setStudent(student);
			newSubmission.setStartTime(LocalDateTime.now());

			LocalDateTime endTime = LocalDateTime.now().plusMinutes(exam.getDurationInMinutes());
			newSubmission.setEndTime(endTime);

			newSubmission.setStatus("IN_PROGRESS");
			newSubmission.setScore(0);

			newSubmission.setShuffledQuestionIds(questionIds);

			return submissionRepository.save(newSubmission);
		}
	}

	@Override
	public McqExamSubmission processAnswer(Long submissionId, Long questionId, String selectedAnswer) {
		McqExamSubmission submission = submissionRepository.findById(submissionId).orElse(null);
		McqQuestion question = questionRepository.findById(questionId).orElse(null);

		if (submission == null || question == null || selectedAnswer == null) {

			return submission;
		}

		if (selectedAnswer.equalsIgnoreCase(question.getCorrectAnswer())) {

			submission.setScore(submission.getScore() + 1);

			submissionRepository.save(submission);
		}

		return submission;
	}

	@Override
	public void completeExam(Long submissionId) {
		McqExamSubmission submission = submissionRepository.findById(submissionId).orElse(null);
		if (submission != null) {
			submission.setStatus("COMPLETED");
			submission.getShuffledQuestionIds().clear();

			submissionRepository.save(submission);
		}
	}

	@Override
	public Page<McqExamSubmission> findAllExamsByStudent(Integer studentId, int pageNo, int pageSize) {

		Sort sort = Sort.by("startTime").descending();
		Pageable pageable = PageRequest.of(pageNo, pageSize, sort);
		return submissionRepository.findByStudentId(studentId, pageable);
	}

	@Override
	public McqResultView getExamResults(Long examId, Integer studentId) {

		Optional<McqExamSubmission> studentSubmissionOpt = submissionRepository.findByStudentIdAndExamId(studentId,
				examId);
		if (studentSubmissionOpt.isEmpty()) {
			return null;
		}
		McqExamSubmission studentSubmission = studentSubmissionOpt.get();

		Optional<McqExamSubmission> topSubmissionOpt = submissionRepository.findTopByExamIdOrderByScoreDesc(examId);
		int topScore = topSubmissionOpt.map(McqExamSubmission::getScore).orElse(0);

		List<McqExamSubmission> leaderboard = submissionRepository.findTop10ByExamIdOrderByScoreDesc(examId);

		return new McqResultView(studentSubmission.getExam(), studentSubmission, topScore, leaderboard);
	}

}
