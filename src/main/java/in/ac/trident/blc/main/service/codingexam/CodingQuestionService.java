// CodingQuestionService.java
package in.ac.trident.blc.main.service.codingexam;

import java.util.List;

import in.ac.trident.blc.main.model.codingexam.CodingQuestion;

public interface CodingQuestionService {
	CodingQuestion createQuestion(CodingQuestion question);

	List<CodingQuestion> getQuestionsByExamId(Long examId);

	CodingQuestion getQuestionById(Long questionId);

	void updateQuestion(CodingQuestion question);

	void deleteQuestion(Long questionId);
}