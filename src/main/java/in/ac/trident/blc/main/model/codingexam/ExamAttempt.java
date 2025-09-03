package in.ac.trident.blc.main.model.codingexam;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonBackReference;

import in.ac.trident.blc.main.model.UserDetails;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class ExamAttempt {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne
	private UserDetails student;

	@ManyToOne
	@JsonBackReference
	private CodingExam exam;

	private LocalDateTime startTime;

	private LocalDateTime endTime;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public UserDetails getStudent() {
		return student;
	}

	public void setStudent(UserDetails student) {
		this.student = student;
	}

	public CodingExam getExam() {
		return exam;
	}

	public void setExam(CodingExam exam) {
		this.exam = exam;
	}

	public LocalDateTime getStartTime() {
		return startTime;
	}

	public void setStartTime(LocalDateTime startTime) {
		this.startTime = startTime;
	}

	public LocalDateTime getEndTime() {
		return endTime;
	}

	public void setEndTime(LocalDateTime endTime) {
		this.endTime = endTime;
	}

}
