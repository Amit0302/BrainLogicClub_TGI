package in.ac.trident.blc.main.service.mcqexam;

import org.springframework.data.domain.Page;

import in.ac.trident.blc.main.model.mcqexam.McqExam;

public interface McqExamService {
	McqExam createExam(McqExam mcqExam);

	Page<McqExam> findAllExams(int pageNo, int pageSize);

	void deleteExamById(Long id);

	McqExam updateExam(McqExam mcqExam);

	McqExam findExamById(Long id);

	Page<McqExam> findAllExamsForStudent(int pageNo, int pageSize);
}
