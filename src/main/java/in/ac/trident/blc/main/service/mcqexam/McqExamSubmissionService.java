package in.ac.trident.blc.main.service.mcqexam;

import org.springframework.data.domain.Page;

import in.ac.trident.blc.main.mcq.view.McqResultView;
import in.ac.trident.blc.main.model.mcqexam.McqExamSubmission;

public interface McqExamSubmissionService {
	McqExamSubmission startExam(Long examId, Integer studentId);

	McqExamSubmission processAnswer(Long submissionId, Long questionId, String selectedAnswer);

	void completeExam(Long submissionId);

	Page<McqExamSubmission> findAllExamsByStudent(Integer studentId, int pageNo, int pageSize);

	McqResultView getExamResults(Long examId, Integer studentId);
}
