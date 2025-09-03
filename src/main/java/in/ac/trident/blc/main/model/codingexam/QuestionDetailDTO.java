package in.ac.trident.blc.main.model.codingexam;

public class QuestionDetailDTO {

	private String title;
	private Integer suggestedDurationInMinutes;
	private Integer totalMarks;

	public QuestionDetailDTO(String title, Integer suggestedDurationInMinutes, Integer totalMarks) {
		this.title = title;
		this.suggestedDurationInMinutes = suggestedDurationInMinutes;
		this.totalMarks = totalMarks;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public Integer getSuggestedDurationInMinutes() {
		return suggestedDurationInMinutes;
	}

	public void setSuggestedDurationInMinutes(Integer suggestedDurationInMinutes) {
		this.suggestedDurationInMinutes = suggestedDurationInMinutes;
	}

	public Integer getTotalMarks() {
		return totalMarks;
	}

	public void setTotalMarks(Integer totalMarks) {
		this.totalMarks = totalMarks;
	}
}
