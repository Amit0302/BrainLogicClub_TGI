package in.ac.trident.blc.main.service.codingexam;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import in.ac.trident.blc.main.model.codingexam.CodingExam;
import in.ac.trident.blc.main.model.codingexam.CodingQuestion;
import in.ac.trident.blc.main.model.codingexam.CodingTestCase;
import in.ac.trident.blc.main.model.codingexam.ExamInstructionsDTO;
import in.ac.trident.blc.main.model.codingexam.LeaderboardEntryDTO;
import in.ac.trident.blc.main.model.codingexam.QuestionDetailDTO;
import in.ac.trident.blc.main.repository.codingexam.CodingExamRepository;
import in.ac.trident.blc.main.repository.codingexam.CodingSubmissionRepository;

@Service
public class CodingExamServiceImpl implements CodingExamService {

	@Autowired
	private CodingExamRepository codingExamRepository;
	@Autowired
	private CodingQuestionService questionService;
	@Autowired
	private CodingTestCaseService testCaseService;
	@Autowired
	private CodingSubmissionRepository submissionRepository;

	@Override
	public CodingExam createExam(CodingExam exam) {
		exam.setCreatedDate(LocalDateTime.now());
		return codingExamRepository.save(exam);
	}

	@Override
	public Page<CodingExam> getAllExamsPaginated(int pageNo, int pageSize) {
		Sort sort = Sort.by("createdDate").descending();
		Pageable pageable = PageRequest.of(pageNo, pageSize, sort);
		return codingExamRepository.findAll(pageable);
	}

	@Override
	public CodingExam getExamById(Long id) {
		return codingExamRepository.findById(id).orElse(null);
	}

	@Override
	public CodingExam updateExam(CodingExam exam) {
		CodingExam existingExam = codingExamRepository.findById(exam.getId()).orElse(null);
		if (existingExam != null) {
			existingExam.setTitle(exam.getTitle());
			existingExam.setDescription(exam.getDescription());
			existingExam.setStatus(exam.getStatus());
			return codingExamRepository.save(existingExam);
		}
		return null;
	}

	@Override
	public void deleteExam(Long id) {
		codingExamRepository.deleteById(id);
	}

	@Override
	public Page<CodingExam> findPaginatedExams(Pageable pageable) {
		return codingExamRepository.findAllWithCustomSort(pageable);
	}

	@Override
	public ExamInstructionsDTO getExamInstructions(Long examId) {
		CodingExam exam = codingExamRepository.findById(examId).orElse(null);
		if (exam == null) {
			return null;
		}

		List<CodingQuestion> questions = questionService.getQuestionsByExamId(examId);

		int totalCalculatedDuration = 0;
		int totalCalculatedMarks = 0;
		List<QuestionDetailDTO> questionDetails = new ArrayList<>();

		for (CodingQuestion question : questions) {
			if (question.getSuggestedDurationInMinutes() != null) {
				totalCalculatedDuration += question.getSuggestedDurationInMinutes();
			}

			// Fetch test cases to calculate marks
			List<CodingTestCase> testCases = testCaseService.getTestCasesByQuestionId(question.getId());
			int totalMarksForQuestion = testCases.size() * 10;

			totalCalculatedMarks += totalMarksForQuestion;

			QuestionDetailDTO detailDTO = new QuestionDetailDTO(question.getTitle(),
					question.getSuggestedDurationInMinutes(), totalMarksForQuestion);
			questionDetails.add(detailDTO);
		}

		return new ExamInstructionsDTO(exam, totalCalculatedDuration, totalCalculatedMarks, questionDetails);
	}

	public List<LeaderboardEntryDTO> getLeaderboardForExam(Long examId) {

		return submissionRepository.findLeaderboardByExamId(examId, PageRequest.of(0, 10));
	}
}
