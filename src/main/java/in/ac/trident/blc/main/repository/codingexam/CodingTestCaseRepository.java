package in.ac.trident.blc.main.repository.codingexam;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import in.ac.trident.blc.main.model.codingexam.CodingQuestion;
import in.ac.trident.blc.main.model.codingexam.CodingTestCase;

public interface CodingTestCaseRepository extends JpaRepository<CodingTestCase, Long> {
	List<CodingTestCase> findByQuestion(CodingQuestion question);

	List<CodingTestCase> findByQuestionAndIsSample(CodingQuestion question, boolean isSample);
}
