package in.ac.trident.blc.main.service.codingexam;

import in.ac.trident.blc.main.model.UserDetails;
import in.ac.trident.blc.main.model.codingexam.CodingExam;
import in.ac.trident.blc.main.model.codingexam.ExamAttempt;

public interface ExamAttemptService {

	ExamAttempt startOrGetAttempt(UserDetails student, CodingExam exam);

	ExamAttempt findAttemptByStudentAndExam(UserDetails student, CodingExam exam);

}
