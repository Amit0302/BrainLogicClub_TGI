package in.ac.trident.blc.main.service.codingexam;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import in.ac.trident.blc.main.model.codingexam.CodingExam;
import in.ac.trident.blc.main.model.codingexam.ExamInstructionsDTO;
import in.ac.trident.blc.main.model.codingexam.LeaderboardEntryDTO;

public interface CodingExamService {
	public CodingExam createExam(CodingExam exam);

	Page<CodingExam> getAllExamsPaginated(int pageNo, int pageSize);

	public CodingExam getExamById(Long id);

	void deleteExam(Long id);

	CodingExam updateExam(CodingExam exam);

	Page<CodingExam> findPaginatedExams(Pageable pageable);

	ExamInstructionsDTO getExamInstructions(Long examId);

	List<LeaderboardEntryDTO> getLeaderboardForExam(Long examId);
}
