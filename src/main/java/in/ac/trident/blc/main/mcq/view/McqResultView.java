package in.ac.trident.blc.main.mcq.view;

import java.util.List;

import in.ac.trident.blc.main.model.mcqexam.McqExam;
import in.ac.trident.blc.main.model.mcqexam.McqExamSubmission;

public class McqResultView {

	private McqExam exam;
	private McqExamSubmission studentSubmission;
	private int topScore;
	private List<McqExamSubmission> leaderboard;

	public McqResultView() {
	}

	public McqResultView(McqExam exam, McqExamSubmission studentSubmission, int topScore,
			List<McqExamSubmission> leaderboard) {
		this.exam = exam;
		this.studentSubmission = studentSubmission;
		this.topScore = topScore;
		this.leaderboard = leaderboard;
	}

	public McqExam getExam() {
		return exam;
	}

	public void setExam(McqExam exam) {
		this.exam = exam;
	}

	public McqExamSubmission getStudentSubmission() {
		return studentSubmission;
	}

	public void setStudentSubmission(McqExamSubmission studentSubmission) {
		this.studentSubmission = studentSubmission;
	}

	public int getTopScore() {
		return topScore;
	}

	public void setTopScore(int topScore) {
		this.topScore = topScore;
	}

	public List<McqExamSubmission> getLeaderboard() {
		return leaderboard;
	}

	public void setLeaderboard(List<McqExamSubmission> leaderboard) {
		this.leaderboard = leaderboard;
	}
}
