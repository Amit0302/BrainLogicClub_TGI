package in.ac.trident.blc.main.model.codingexam;

import java.util.List;

public class ExamInstructionsDTO {

	private CodingExam exam;
	private int totalCalculatedDuration;
	private int totalMarks; // Placeholder for now
	private List<QuestionDetailDTO> questionDetails;

	public ExamInstructionsDTO(CodingExam exam, int totalCalculatedDuration, int totalMarks,
			List<QuestionDetailDTO> questionDetails) {
		this.exam = exam;
		this.totalCalculatedDuration = totalCalculatedDuration;
		this.totalMarks = totalMarks;
		this.questionDetails = questionDetails;
	}

	public CodingExam getExam() {
		return exam;
	}

	public void setExam(CodingExam exam) {
		this.exam = exam;
	}

	public int getTotalCalculatedDuration() {
		return totalCalculatedDuration;
	}

	public void setTotalCalculatedDuration(int totalCalculatedDuration) {
		this.totalCalculatedDuration = totalCalculatedDuration;
	}

	public int getTotalMarks() {
		return totalMarks;
	}

	public void setTotalMarks(int totalMarks) {
		this.totalMarks = totalMarks;
	}

	public List<QuestionDetailDTO> getQuestionDetails() {
		return questionDetails;
	}

	public void setQuestionDetails(List<QuestionDetailDTO> questionDetails) {
		this.questionDetails = questionDetails;
	}
}