package in.ac.trident.blc.main.repository.mcqexam;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import in.ac.trident.blc.main.model.mcqexam.McqExamSubmission;

public interface McqExamSubmissionRepository extends JpaRepository<McqExamSubmission, Long> {

	Optional<McqExamSubmission> findByStudentIdAndExamId(Integer studentId, Long examId);

	Page<McqExamSubmission> findByStudentIdAndStatus(Integer studentId, String status, Pageable pageable);

	Page<McqExamSubmission> findByStudentId(Integer studentId, Pageable pageable);

	Optional<McqExamSubmission> findTopByExamIdOrderByScoreDesc(Long examId);

	List<McqExamSubmission> findTop10ByExamIdOrderByScoreDesc(Long examId);

}
