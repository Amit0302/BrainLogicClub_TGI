package in.ac.trident.blc.main.service.codingexam;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import in.ac.trident.blc.main.model.codingexam.CodingQuestion;
import in.ac.trident.blc.main.model.codingexam.CodingTestCase;
import in.ac.trident.blc.main.repository.codingexam.CodingQuestionRepository;
import in.ac.trident.blc.main.repository.codingexam.CodingTestCaseRepository;

@Service
public class CodingTestCaseServiceImpl implements CodingTestCaseService {

	@Autowired
	private CodingTestCaseRepository testCaseRepository;

	@Autowired
	private CodingQuestionRepository questionRepository;

	@Override
	public List<CodingTestCase> getTestCasesByQuestionId(Long questionId) {
		CodingQuestion question = questionRepository.findById(questionId).orElse(null);
		if (question == null)
			return null;
		return testCaseRepository.findByQuestion(question);
	}

	@Override
	public CodingTestCase saveTestCase(CodingTestCase testCase) {
		return testCaseRepository.save(testCase);
	}

	@Override
	public CodingTestCase getTestCaseById(Long testCaseId) {
		return testCaseRepository.findById(testCaseId).orElse(null);
	}

	@Override
	public void deleteTestCaseById(Long testCaseId) {
		testCaseRepository.deleteById(testCaseId);
	}

	@Override
	public CodingTestCase updateTestCase(CodingTestCase testCase) {

		return testCaseRepository.save(testCase);
	}

	@Override
	public List<CodingTestCase> findSampleTestCasesByQuestion(CodingQuestion question) {

		return testCaseRepository.findByQuestionAndIsSample(question, true);
	}
}
