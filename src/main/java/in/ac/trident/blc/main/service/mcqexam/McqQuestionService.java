package in.ac.trident.blc.main.service.mcqexam;

import org.springframework.data.domain.Page;

import in.ac.trident.blc.main.model.mcqexam.McqQuestion;

public interface McqQuestionService {

	McqQuestion createQuestion(McqQuestion question);

	Page<McqQuestion> findQuestionsByExamId(Long examId, int pageNo, int pageSize);

	McqQuestion findQuestionById(Long questionId);

	McqQuestion updateQuestion(McqQuestion question);

	void deleteQuestionById(Long questionId);

	long countQuestionsByExamId(Long examId);

}
