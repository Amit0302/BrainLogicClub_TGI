package in.ac.trident.blc.main.model.mcqexam;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import in.ac.trident.blc.main.model.UserDetails;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "mcq_exam_submissions")
public class McqExamSubmission {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "student_id", nullable = false)
	@JsonIgnore
	private UserDetails student;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "exam_id", nullable = false)
	@JsonIgnore
	private McqExam exam;

	@Column(nullable = false)
	private int score = 0;

	private String status;

	private LocalDateTime startTime;

	private LocalDateTime endTime;

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "mcq_shuffled_question_ids", joinColumns = @JoinColumn(name = "submission_id"))
	@OrderColumn
	@Column(name = "question_id")
	private List<Long> shuffledQuestionIds = new ArrayList<>();

	public List<Long> getShuffledQuestionIds() {
		return shuffledQuestionIds;
	}

	public void setShuffledQuestionIds(List<Long> shuffledQuestionIds) {
		this.shuffledQuestionIds = shuffledQuestionIds;
	}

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

	public McqExam getExam() {
		return exam;
	}

	public void setExam(McqExam exam) {
		this.exam = exam;
	}

	public int getScore() {
		return score;
	}

	public void setScore(int score) {
		this.score = score;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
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