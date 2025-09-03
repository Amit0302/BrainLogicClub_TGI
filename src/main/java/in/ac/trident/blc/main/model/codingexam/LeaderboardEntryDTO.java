package in.ac.trident.blc.main.model.codingexam;

public class LeaderboardEntryDTO {
	private String studentName;
	private String regNo;
	private Integer totalMarks;

	public LeaderboardEntryDTO(String studentName, String regNo, Long totalMarks) {
		this.studentName = studentName;
		this.regNo = regNo;
		this.totalMarks = totalMarks != null ? totalMarks.intValue() : 0;
	}

	public String getStudentName() {
		return studentName;
	}

	public void setStudentName(String studentName) {
		this.studentName = studentName;
	}

	public String getRegNo() {
		return regNo;
	}

	public void setRegNo(String regNo) {
		this.regNo = regNo;
	}

	public Integer getTotalMarks() {
		return totalMarks;
	}

	public void setTotalMarks(Integer totalMarks) {
		this.totalMarks = totalMarks;
	}

}