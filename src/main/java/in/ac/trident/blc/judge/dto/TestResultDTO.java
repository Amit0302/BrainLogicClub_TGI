package in.ac.trident.blc.judge.dto;

public class TestResultDTO {

	private String status;
	private String output;
	private String error;
	private Double time;
	private Long memory;

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getOutput() {
		return output;
	}

	public void setOutput(String output) {
		this.output = output;
	}

	// 👇 NEW GETTER AND SETTER 👇
	public String getError() {
		return error;
	}

	public void setError(String error) {
		this.error = error;
	}

	public Double getTime() {
		return time;
	}

	public void setTime(Double time) {
		this.time = time;
	}

	public Long getMemory() {
		return memory;
	}

	public void setMemory(Long memory) {
		this.memory = memory;
	}
}