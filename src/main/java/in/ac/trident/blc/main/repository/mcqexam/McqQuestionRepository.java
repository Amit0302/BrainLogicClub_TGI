package in.ac.trident.blc.main.repository.mcqexam;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import in.ac.trident.blc.main.model.mcqexam.McqQuestion;

public interface McqQuestionRepository extends JpaRepository<McqQuestion, Long> {

	Page<McqQuestion> findByExamId(Long examId, Pageable pageable);

	long countByExamId(Long examId);

	McqQuestion findFirstByExamIdOrderByIdAsc(Long examId);

	@Query("SELECT q.id FROM McqQuestion q WHERE q.exam.id = :examId ORDER BY q.id")
	List<Long> findIdsByExamId(Long examId);

}
