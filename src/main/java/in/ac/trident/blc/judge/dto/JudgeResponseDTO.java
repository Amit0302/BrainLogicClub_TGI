package in.ac.trident.blc.judge.dto;

import java.util.List;

public class JudgeResponseDTO {
	private Long submissionId;
	private String overallStatus;
	private String compileError;
	private List<TestResultDTO> results;

	public Long getSubmissionId() {
		return submissionId;
	}

	public void setSubmissionId(Long submissionId) {
		this.submissionId = submissionId;
	}

	public String getOverallStatus() {
		return overallStatus;
	}

	public void setOverallStatus(String overallStatus) {
		this.overallStatus = overallStatus;
	}

	public String getCompileError() {
		return compileError;
	}

	public void setCompileError(String compileError) {
		this.compileError = compileError;
	}

	public List<TestResultDTO> getResults() {
		return results;
	}

	public void setResults(List<TestResultDTO> results) {
		this.results = results;
	}
}