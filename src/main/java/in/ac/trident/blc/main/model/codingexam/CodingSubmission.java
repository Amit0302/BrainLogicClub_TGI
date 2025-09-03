package in.ac.trident.blc.main.model.codingexam;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonBackReference;

import in.ac.trident.blc.main.model.UserDetails;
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
public class CodingSubmission {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne
	@JsonBackReference
	private CodingExam exam;

	@ManyToOne
	@JsonBackReference
	private CodingQuestion question;

	@ManyToOne
	private UserDetails student;

	private String language;

	@Lob
	@Column(length = 10000)
	private String code;

	private String resultStatus;
	@Lob

	private Integer marksObtained;
	private Integer totalMark;

	public Integer getTotalMark() {
		return totalMark;
	}

	public void setTotalMark(Integer totalMark) {
		this.totalMark = totalMark;
	}

	private int passedCases;
	private int totalCases;

	private LocalDateTime submittedAt;

	@Lob
	private String compileError;

	@OneToMany(mappedBy = "submission", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<TestCaseResult> testCaseResults = new ArrayList<>();

	public Long getId() {
		return id;
	}

	public String getCompileError() {
		return compileError;
	}

	public void setCompileError(String compileError) {
		this.compileError = compileError;
	}

	public List<TestCaseResult> getTestCaseResults() {
		return testCaseResults;
	}

	public void setTestCaseResults(List<TestCaseResult> testCaseResults) {
		this.testCaseResults = testCaseResults;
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

	public CodingQuestion getQuestion() {
		return question;
	}

	public void setQuestion(CodingQuestion question) {
		this.question = question;
	}

	public UserDetails getStudent() {
		return student;
	}

	public void setStudent(UserDetails student) {
		this.student = student;
	}

	public String getLanguage() {
		return language;
	}

	public void setLanguage(String language) {
		this.language = language;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getResultStatus() {
		return resultStatus;
	}

	public void setResultStatus(String resultStatus) {
		this.resultStatus = resultStatus;
	}

	public Integer getMarksObtained() {
		return marksObtained;
	}

	public void setMarksObtained(Integer marksObtained) {
		this.marksObtained = marksObtained;
	}

	public int getPassedCases() {
		return passedCases;
	}

	public void setPassedCases(int passedCases) {
		this.passedCases = passedCases;
	}

	public int getTotalCases() {
		return totalCases;
	}

	public void setTotalCases(int totalCases) {
		this.totalCases = totalCases;
	}

	public LocalDateTime getSubmittedAt() {
		return submittedAt;
	}

	public void setSubmittedAt(LocalDateTime submittedAt) {
		this.submittedAt = submittedAt;
	}
}
