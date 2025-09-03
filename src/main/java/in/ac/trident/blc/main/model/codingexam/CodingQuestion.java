package in.ac.trident.blc.main.model.codingexam;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

@Entity
public class CodingQuestion {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne
	@JsonBackReference
	private CodingExam exam;

	private String title;

	@Lob
	private String objective;

	@Lob
	private String task;

	@Column(length = 1000)
	private String inputFormat;

	@Column(length = 1000)
	private String constraints;

	@Column(length = 1000)
	private String outputFormat;

	private Integer timeLimitSeconds;

	private LocalDateTime createdDate;

	private Integer suggestedDurationInMinutes;

	public Integer getSuggestedDurationInMinutes() {
		return suggestedDurationInMinutes;
	}

	public void setSuggestedDurationInMinutes(Integer suggestedDurationInMinutes) {
		this.suggestedDurationInMinutes = suggestedDurationInMinutes;
	}

	@OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
	@JsonManagedReference
	private List<CodingTestCase> testCases;

	@OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
	@JsonManagedReference
	private List<CodingSubmission> submissions;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public CodingExam getExam() {
		return exam;
	}

	public void setExam(CodingExam exam) {
		this.exam = exam;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getObjective() {
		return objective;
	}

	public void setObjective(String objective) {
		this.objective = objective;
	}

	public String getTask() {
		return task;
	}

	public void setTask(String task) {
		this.task = task;
	}

	public String getInputFormat() {
		return inputFormat;
	}

	public void setInputFormat(String inputFormat) {
		this.inputFormat = inputFormat;
	}

	public String getConstraints() {
		return constraints;
	}

	public void setConstraints(String constraints) {
		this.constraints = constraints;
	}

	public String getOutputFormat() {
		return outputFormat;
	}

	public void setOutputFormat(String outputFormat) {
		this.outputFormat = outputFormat;
	}

	public Integer getTimeLimitSeconds() {
		return timeLimitSeconds;
	}

	public void setTimeLimitSeconds(Integer timeLimitSeconds) {
		this.timeLimitSeconds = timeLimitSeconds;
	}

	public LocalDateTime getCreatedDate() {
		return createdDate;
	}

	public void setCreatedDate(LocalDateTime createdDate) {
		this.createdDate = createdDate;
	}

	public List<CodingTestCase> getTestCases() {
		return testCases;
	}

	public void setTestCases(List<CodingTestCase> testCases) {
		this.testCases = testCases;
	}

	public List<CodingSubmission> getSubmissions() {
		return submissions;
	}

	public void setSubmissions(List<CodingSubmission> submissions) {
		this.submissions = submissions;
	}
}