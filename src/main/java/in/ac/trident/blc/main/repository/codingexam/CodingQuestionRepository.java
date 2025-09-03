package in.ac.trident.blc.main.repository.codingexam;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import in.ac.trident.blc.main.model.codingexam.CodingQuestion;

public interface CodingQuestionRepository extends JpaRepository<CodingQuestion, Long> {
	List<CodingQuestion> findByExamId(Long examId);
}
