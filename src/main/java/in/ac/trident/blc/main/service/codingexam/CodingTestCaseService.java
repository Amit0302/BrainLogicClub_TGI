package in.ac.trident.blc.main.service.codingexam;

import java.util.List;

import in.ac.trident.blc.main.model.codingexam.CodingQuestion;
import in.ac.trident.blc.main.model.codingexam.CodingTestCase;

public interface CodingTestCaseService {

	List<CodingTestCase> getTestCasesByQuestionId(Long questionId);

	CodingTestCase saveTestCase(CodingTestCase testCase);

	CodingTestCase getTestCaseById(Long testCaseId);

	void deleteTestCaseById(Long testCaseId);

	CodingTestCase updateTestCase(CodingTestCase testCase);

	List<CodingTestCase> findSampleTestCasesByQuestion(CodingQuestion question);

}
