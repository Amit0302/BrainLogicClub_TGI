package in.ac.trident.blc.main.service.mcqexam;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import in.ac.trident.blc.main.model.mcqexam.McqExam;
import in.ac.trident.blc.main.repository.mcqexam.McqExamRepository;

@Service
public class McqExamServiceImpl implements McqExamService {

	@Autowired
	private McqExamRepository mcqExamRepository;

	@Override
	public McqExam createExam(McqExam mcqExam) {
		return mcqExamRepository.save(mcqExam);
	}

	@Override
	public Page<McqExam> findAllExams(int pageNo, int pageSize) {
		Sort sort = Sort.by("createdAt").descending();
		Pageable pageable = PageRequest.of(pageNo, pageSize, sort);

		return mcqExamRepository.findAll(pageable);
	}

	@Override
	public void deleteExamById(Long id) {
		mcqExamRepository.deleteById(id);

	}

	@Override
	public McqExam updateExam(McqExam mcqExam) {
		return mcqExamRepository.save(mcqExam);
	}

	@Override
	public McqExam findExamById(Long id) {

		return mcqExamRepository.findById(id).get();
	}

	@Override
	public Page<McqExam> findAllExamsForStudent(int pageNo, int pageSize) {

		Sort sort = Sort.by(Sort.Order.asc("status"), Sort.Order.desc("createdAt"));

		Pageable pageable = PageRequest.of(pageNo, pageSize, sort);
		return mcqExamRepository.findAll(pageable);
	}

}
