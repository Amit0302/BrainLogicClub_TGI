package in.ac.trident.blc.main.repository.codingexam;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import in.ac.trident.blc.main.model.UserDetails;
import in.ac.trident.blc.main.model.codingexam.CodingExam;
import in.ac.trident.blc.main.model.codingexam.ExamAttempt;

public interface ExamAttemptRepository extends JpaRepository<ExamAttempt, Long> {

	Optional<ExamAttempt> findByStudentAndExam(UserDetails student, CodingExam exam);

	ExamAttempt findAttemptByStudentAndExam(UserDetails student, CodingExam exam);

}
