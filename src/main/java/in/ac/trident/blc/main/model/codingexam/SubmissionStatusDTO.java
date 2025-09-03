package in.ac.trident.blc.main.model.codingexam;

public class SubmissionStatusDTO {

	private String resultStatus;
	private int passedCases;
	private int totalCases;
	private Integer marksObtained;

	private String compileError;

	public SubmissionStatusDTO(CodingSubmission submission) {
		this.resultStatus = submission.getResultStatus();
		this.passedCases = submission.getPassedCases();
		this.totalCases = submission.getTotalCases();
		this.marksObtained = submission.getMarksObtained();
	}

	public String getResultStatus() {
		return resultStatus;
	}

	public void setResultStatus(String resultStatus) {
		this.resultStatus = resultStatus;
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

	public Integer getMarksObtained() {
		return marksObtained;
	}

	public void setMarksObtained(Integer marksObtained) {
		this.marksObtained = marksObtained;
	}

	public String getCompileError() {
		return compileError;
	}

	public void setCompileError(String compileError) {
		this.compileError = compileError;
	}
}
