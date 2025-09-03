package in.ac.trident.blc.main.service.codingexam;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import in.ac.trident.blc.main.model.codingexam.CodingQuestion;
import in.ac.trident.blc.main.repository.codingexam.CodingQuestionRepository;

@Service
public class CodingQuestionServiceImpl implements CodingQuestionService {

	@Autowired
	private CodingQuestionRepository codingQuestionRepository;

	@Override
	public CodingQuestion createQuestion(CodingQuestion question) {
		question.setCreatedDate(LocalDateTime.now());
		return codingQuestionRepository.save(question);
	}

	@Override
	public List<CodingQuestion> getQuestionsByExamId(Long examId) {
		return codingQuestionRepository.findByExamId(examId);
	}

	@Override
	public CodingQuestion getQuestionById(Long questionId) {
		return codingQuestionRepository.findById(questionId).orElse(null);
	}

	@Override
	public void updateQuestion(CodingQuestion updatedQuestionData) {

		CodingQuestion existingQuestion = codingQuestionRepository.findById(updatedQuestionData.getId()).orElse(null);

		if (existingQuestion != null) {
			existingQuestion.setTitle(updatedQuestionData.getTitle());
			existingQuestion.setObjective(updatedQuestionData.getObjective());
			existingQuestion.setTask(updatedQuestionData.getTask());
			existingQuestion.setInputFormat(updatedQuestionData.getInputFormat());
			existingQuestion.setOutputFormat(updatedQuestionData.getOutputFormat());
			existingQuestion.setConstraints(updatedQuestionData.getConstraints());
			existingQuestion.setTimeLimitSeconds(updatedQuestionData.getTimeLimitSeconds());
			existingQuestion.setSuggestedDurationInMinutes(updatedQuestionData.getSuggestedDurationInMinutes());

			codingQuestionRepository.save(existingQuestion);
		}

	}

	@Override
	public void deleteQuestion(Long questionId) {
		codingQuestionRepository.deleteById(questionId);
	}
}
