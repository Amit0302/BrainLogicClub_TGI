package in.ac.trident.blc.main.service.codingexam;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import in.ac.trident.blc.main.model.UserDetails;
import in.ac.trident.blc.main.model.codingexam.CodingExam;
import in.ac.trident.blc.main.model.codingexam.CodingQuestion;
import in.ac.trident.blc.main.model.codingexam.ExamAttempt;
import in.ac.trident.blc.main.repository.codingexam.ExamAttemptRepository;

@Service
public class ExamAttemptServiceImpl implements ExamAttemptService {

	@Autowired
	private ExamAttemptRepository examAttemptRepository;

	@Autowired
	private CodingQuestionService questionService;

	@Override
	public ExamAttempt startOrGetAttempt(UserDetails student, CodingExam exam) {

		return examAttemptRepository.findByStudentAndExam(student, exam).orElseGet(() -> {

			ExamAttempt newAttempt = new ExamAttempt();
			newAttempt.setStudent(student);
			newAttempt.setExam(exam);
			newAttempt.setStartTime(LocalDateTime.now());

			List<CodingQuestion> questions = questionService.getQuestionsByExamId(exam.getId());
			int totalDurationInMinutes = questions.stream()
					.mapToInt(q -> q.getSuggestedDurationInMinutes() != null ? q.getSuggestedDurationInMinutes() : 0)
					.sum();

			newAttempt.setEndTime(newAttempt.getStartTime().plusMinutes(totalDurationInMinutes));

			return examAttemptRepository.save(newAttempt);
		});
	}

	@Override
	public ExamAttempt findAttemptByStudentAndExam(UserDetails student, CodingExam exam) {

		return examAttemptRepository.findByStudentAndExam(student, exam).orElse(null);
	}
}
