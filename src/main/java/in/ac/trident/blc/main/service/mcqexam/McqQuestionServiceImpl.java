package in.ac.trident.blc.main.service.mcqexam;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import in.ac.trident.blc.main.model.mcqexam.McqQuestion;
import in.ac.trident.blc.main.repository.mcqexam.McqQuestionRepository;

@Service
public class McqQuestionServiceImpl implements McqQuestionService {

	@Autowired
	private McqQuestionRepository mcqQuestionRepository;

	@Override
	public McqQuestion createQuestion(McqQuestion question) {
		return mcqQuestionRepository.save(question);
	}

	@Override
	public Page<McqQuestion> findQuestionsByExamId(Long examId, int pageNo, int pageSize) {
		Sort sort = Sort.by("id").descending();
		Pageable pageable = PageRequest.of(pageNo, pageSize, sort);
		return mcqQuestionRepository.findByExamId(examId, pageable);
	}

	@Override
	public McqQuestion findQuestionById(Long questionId) {
		return mcqQuestionRepository.findById(questionId).get();
	}

	@Override
	public McqQuestion updateQuestion(McqQuestion question) {
		return mcqQuestionRepository.save(question);
	}

	@Override
	public void deleteQuestionById(Long questionId) {
		mcqQuestionRepository.deleteById(questionId);

	}

	@Override
	public long countQuestionsByExamId(Long examId) {
		return mcqQuestionRepository.countByExamId(examId);
	}

}
