package in.ac.trident.blc.main.controller;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationAdapter;
// Add these imports for the fix
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import in.ac.trident.blc.judge.dto.JudgeRequestDTO;
import in.ac.trident.blc.judge.dto.JudgeResponseDTO; // The DTO you copied over
import in.ac.trident.blc.judge.dto.TestCaseDTO;
import in.ac.trident.blc.judge.dto.TestResultDTO;
import in.ac.trident.blc.main.mcq.view.McqResultView;
import in.ac.trident.blc.main.model.UserDetails;
import in.ac.trident.blc.main.model.codingexam.CodeSaveRequestDTO;
import in.ac.trident.blc.main.model.codingexam.CodingExam;
import in.ac.trident.blc.main.model.codingexam.CodingQuestion;
import in.ac.trident.blc.main.model.codingexam.CodingSubmission;
import in.ac.trident.blc.main.model.codingexam.CodingTestCase;
import in.ac.trident.blc.main.model.codingexam.ExamAttempt;
import in.ac.trident.blc.main.model.codingexam.ExamInstructionsDTO;
import in.ac.trident.blc.main.model.codingexam.LeaderboardEntryDTO;
import in.ac.trident.blc.main.model.codingexam.TestCaseResult;
import in.ac.trident.blc.main.model.mcqexam.McqExam;
import in.ac.trident.blc.main.model.mcqexam.McqExamSubmission;
import in.ac.trident.blc.main.model.mcqexam.McqQuestion;
import in.ac.trident.blc.main.repository.UserDetailsRepository;
import in.ac.trident.blc.main.repository.mcqexam.McqExamSubmissionRepository;
import in.ac.trident.blc.main.service.UserDetailsService;
import in.ac.trident.blc.main.service.codingexam.CodingExamService;
import in.ac.trident.blc.main.service.codingexam.CodingQuestionService;
import in.ac.trident.blc.main.service.codingexam.CodingSubmissionService;
import in.ac.trident.blc.main.service.codingexam.CodingTestCaseService;
import in.ac.trident.blc.main.service.codingexam.ExamAttemptService;
import in.ac.trident.blc.main.service.mcqexam.McqExamService;
import in.ac.trident.blc.main.service.mcqexam.McqExamSubmissionService;
import in.ac.trident.blc.main.service.mcqexam.McqQuestionService;

@Controller
@RequestMapping("/student")
public class StudentController {
	@Autowired
	private UserDetailsService userDetailsService;
	@Autowired
	private CodingExamService examService;
	@Autowired
	private CodingTestCaseService testCaseService;

	@Autowired
	private CodingQuestionService questionService;

	@Autowired
	private CodingSubmissionService submissionService;

	@Autowired
	private UserDetailsRepository userDetailsRepo;
	@Autowired
	private ExamAttemptService examAttemptService;

	@Autowired
	private SimpMessagingTemplate messagingTemplate;
	@Autowired
	private McqExamService mcqExamService;

	@Autowired
	private McqQuestionService mcqQuestionService;

	@Autowired
	private McqExamSubmissionService mcqExamSubmissionService;
	@Autowired
	private McqExamSubmissionRepository mcqExamSubmissionRepository;
	@Value("${judge.engine.url}")
	private String judgeUrl;

	@GetMapping("/")
	public String openHomePage() {
		return "student/dashboard";
	}

	@GetMapping("/profile/{id}")
	public String openProfilePage(@PathVariable Integer id, Model model) {
		UserDetails currentStudent = userDetailsService.getUserDetailsById(id);
		model.addAttribute("student", currentStudent);
		return "student/profile";
	}

	@PostMapping("/updateProfile")
	public String updateProfilePage(@ModelAttribute UserDetails userDetails, @RequestParam("image") MultipartFile file,
			RedirectAttributes ra) {
		try {
			userDetailsService.updateUserProfile(userDetails, file);
			ra.addFlashAttribute("successMsg", "Profile updated successfully!");
		} catch (Exception e) {
			ra.addFlashAttribute("errorMsg", "Error updating profile: " + e.getMessage());
		}
		return "redirect:/student/profile/" + userDetails.getId();
	}

	@PostMapping("/changePassword")
	public String updateProfilePassword(@RequestParam("id") Integer id, @RequestParam("newPassword") String password,
			RedirectAttributes ra) {
		UserDetails currentStudent = userDetailsService.getUserDetailsById(id);
		Boolean status = userDetailsService.updateProfilePassword(currentStudent, password);
		if (status) {
			ra.addFlashAttribute("successMsg", "Password updated successfully");
		} else {
			ra.addFlashAttribute("errorMsg", "Password updating Failed");
		}
		return "redirect:/student/profile/" + id;
	}

	@GetMapping("/exams")
	public String showAllExamsForStudent(Model model, @RequestParam(name = "page", defaultValue = "0") int page,
			Principal principal) {

		int pageSize = 5;
		Pageable pageable = PageRequest.of(page, pageSize);
		Page<CodingExam> examPage = examService.findPaginatedExams(pageable);

		UserDetails student = userDetailsRepo.findByCollegeEmail(principal.getName());
		List<CodingExam> attendedExams = submissionService.findExamsAttendedByStudent(student);

		Set<Long> attendedExamIds = attendedExams.stream().map(CodingExam::getId).collect(Collectors.toSet());

		model.addAttribute("exams", examPage.getContent());
		model.addAttribute("examPage", examPage);
		model.addAttribute("currentPage", page);
		model.addAttribute("totalPages", examPage.getTotalPages());
		model.addAttribute("attendedExamIds", attendedExamIds);

		if (examPage.getTotalPages() > 0) {
			int windowSize = 5;
			int startPage = Math.max(0, page - 2);
			int endPage = Math.min(examPage.getTotalPages() - 1, page + 2);
			if (page < 2) {
				endPage = Math.min(windowSize - 1, examPage.getTotalPages() - 1);
			}
			if (page > examPage.getTotalPages() - 3) {
				startPage = Math.max(0, examPage.getTotalPages() - windowSize);
			}
			List<Integer> pageNumbers = IntStream.rangeClosed(startPage, endPage).boxed().collect(Collectors.toList());
			model.addAttribute("pageNumbers", pageNumbers);
		}

		return "student/exam-list";
	}

	@GetMapping("/exam/{examId}")
	public String showExamInstructions(@PathVariable Long examId, Model model, Principal principal) {

		UserDetails student = userDetailsRepo.findByCollegeEmail(principal.getName());
		CodingExam exam = examService.getExamById(examId);
		List<CodingQuestion> questions = questionService.getQuestionsByExamId(examId);
		CodingQuestion currentQuestion = questions.get(0);

		CodingSubmission submission = submissionService.getSubmissionByStudentAndExamAndQuestion(student, exam,
				currentQuestion);

		if (submission != null && submission.getResultStatus() != null && !submission.getResultStatus().isEmpty()) {
			return "redirect:/student/are-you-lost";
		}

		ExamInstructionsDTO instructionsDTO = examService.getExamInstructions(examId);
		if (instructionsDTO == null || !"Open".equalsIgnoreCase(instructionsDTO.getExam().getStatus())) {
			return "redirect:/student/exams";
		}
		model.addAttribute("instructions", instructionsDTO);
		model.addAttribute("languages", Arrays.asList("Java", "C++", "Python"));
		return "student/exam-instructions";
	}

	@GetMapping("/exam/{examId}/start")
	public String startExam(@PathVariable Long examId, @RequestParam("language") String language, Principal principal) {

		UserDetails student = userDetailsRepo.findByCollegeEmail(principal.getName());

		List<CodingQuestion> questions = questionService.getQuestionsByExamId(examId);
		if (questions.isEmpty()) {
			return "redirect:/student/exams";
		}

		for (CodingQuestion question : questions) {
			CodingExam exam = examService.getExamById(examId);
			CodingSubmission submission = submissionService.getSubmissionByStudentAndExamAndQuestion(student, exam,
					question);

			if (submission == null) {
				CodeSaveRequestDTO initialSave = new CodeSaveRequestDTO();
				initialSave.setQuestionId(question.getId());
				initialSave.setCode("");
				initialSave.setLanguage(language);
				submissionService.saveProgress(student, initialSave);
			} else {
				return "redirect:/student/are-you-lost";
			}
		}

		Long firstQuestionId = questions.get(0).getId();

		return "redirect:/student/exam/" + examId + "/question/" + firstQuestionId;
	}

	@GetMapping("/exam/{examId}/question/{questionId}")
	public String showQuestionPage(@PathVariable Long examId, @PathVariable Long questionId, Model model,
			Principal principal) {

		CodingExam exam = examService.getExamById(examId);
		List<CodingQuestion> questions = questionService.getQuestionsByExamId(examId);
		CodingQuestion currentQuestion = questions.stream().filter(q -> q.getId().equals(questionId)).findFirst()
				.orElse(null);

		if (exam == null || !"Open".equalsIgnoreCase(exam.getStatus()) || currentQuestion == null) {
			return "redirect:/student/exams";
		}

		UserDetails student = userDetailsRepo.findByCollegeEmail(principal.getName());

		ExamAttempt attempt = examAttemptService.startOrGetAttempt(student, exam);
		model.addAttribute("examEndTime", attempt.getEndTime());

		CodingSubmission submission = submissionService.getSubmissionByStudentAndExamAndQuestion(student, exam,
				currentQuestion);

		if (submission != null && "COMPLETED".equals(submission.getResultStatus())) {

			return "redirect:/student/are-you-lost";
		}

		if (submission != null) {
			model.addAttribute("savedCode", submission.getCode());
			model.addAttribute("savedLanguage", submission.getLanguage());
		} else {
			model.addAttribute("savedCode", "// Start your code here");
			model.addAttribute("savedLanguage", "java");
		}

		model.addAttribute("exam", exam);
		model.addAttribute("questions", questions);
		model.addAttribute("currentQuestion", currentQuestion);
		model.addAttribute("sampleTestCases", testCaseService.findSampleTestCasesByQuestion(currentQuestion));

		int totalDuration = questions.stream()
				.mapToInt(q -> q.getSuggestedDurationInMinutes() != null ? q.getSuggestedDurationInMinutes() : 0).sum();
		model.addAttribute("totalDurationInMinutes", totalDuration);

		return "student/coding-page";
	}

	@PostMapping("/api/run")
	@ResponseBody
	public ResponseEntity<Map<String, Long>> initiateRun(@RequestBody CodeSaveRequestDTO dto, Principal principal) {

		UserDetails student = userDetailsRepo.findByCollegeEmail(principal.getName());
		CodingQuestion question = questionService.getQuestionById(dto.getQuestionId());
		CodingExam exam = question.getExam();
		CodingSubmission submission = submissionService.getSubmissionByStudentAndExamAndQuestion(student, exam,
				question);

		submission.setCode(dto.getCode());
		submission.setResultStatus("IN_PROGRESS");
		submissionService.saveSubmission(submission);

		JudgeRequestDTO judgeRequest = new JudgeRequestDTO();
		judgeRequest.setSubmissionId(submission.getId());
		judgeRequest.setSourceCode(dto.getCode());

		judgeRequest.setLanguage(dto.getLanguage());

		judgeRequest.setTimeLimitSeconds(question.getTimeLimitSeconds());

		List<CodingTestCase> allTestCases = testCaseService.getTestCasesByQuestionId(dto.getQuestionId());
		List<TestCaseDTO> testCaseDTOs = allTestCases.stream()
				.map(tc -> new TestCaseDTO(tc.getInput(), tc.getExpectedOutput())).collect(Collectors.toList());
		judgeRequest.setTestCases(testCaseDTOs);

		RestTemplate restTemplate = new RestTemplate();

		try {
			restTemplate.postForObject(judgeUrl, judgeRequest, String.class);
		} catch (Exception e) {
			System.out.println("Could not Connect to the Judge");
			return ResponseEntity.status(500).build();
		}

		return ResponseEntity.ok(Map.of("submissionId", submission.getId()));
	}

	@PostMapping("/api/callback/result")
	@ResponseBody
	@Transactional
	public ResponseEntity<String> handleJudgeCallback(@RequestBody JudgeResponseDTO judgeResponse) {
		Long submissionId = judgeResponse.getSubmissionId();

		CodingSubmission submission = submissionService.findById(submissionId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Submission not found"));

		submission.getTestCaseResults().clear();
		submission.setCompileError(null);

		String overallStatus = judgeResponse.getOverallStatus();
		submission.setResultStatus(overallStatus);
		submission.setSubmittedAt(LocalDateTime.now());

		if ("COMPILATION_ERROR".equals(overallStatus)) {
			submission.setPassedCases(0);
			submission.setMarksObtained(0);
			submission.setCompileError(judgeResponse.getCompileError());

		} else {
			long passedCount = 0;

			List<CodingTestCase> originalTestCases = testCaseService
					.getTestCasesByQuestionId(submission.getQuestion().getId());
			List<TestResultDTO> judgeResults = judgeResponse.getResults();

			if (judgeResults != null && originalTestCases.size() == judgeResults.size()) {
				for (int i = 0; i < judgeResults.size(); i++) {
					TestResultDTO resultDto = judgeResults.get(i);
					CodingTestCase originalCase = originalTestCases.get(i);

					TestCaseResult newResult = new TestCaseResult();

					newResult.setSubmission(submission);
					newResult.setTestCaseNumber(i + 1);

					newResult.setInput(originalCase.getInput());
					newResult.setExpectedOutput(originalCase.getExpectedOutput());

					newResult.setStatus(resultDto.getStatus());
					newResult.setActualOutput(resultDto.getOutput());
					newResult.setErrorDetails(resultDto.getError());

					submission.getTestCaseResults().add(newResult);

					if ("Accepted".equals(resultDto.getStatus())) {
						passedCount++;
					}
				}
			}

			submission.setPassedCases((int) passedCount);
			submission.setMarksObtained((int) passedCount * 10);
		}

		submissionService.saveSubmission(submission);

		TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronizationAdapter() {
			@Override
			public void afterCommit() {
				messagingTemplate.convertAndSend("/topic/judge-results/" + submissionId, submission);
			}
		});

		return ResponseEntity.ok("Result processed successfully");
	}

	@PostMapping("/api/save-progress")
	@ResponseBody
	public ResponseEntity<String> saveCodeProgress(@RequestBody CodeSaveRequestDTO dto, Principal principal) {
		if (principal == null) {
			return ResponseEntity.status(401).body("User not logged in.");
		}
		UserDetails student = userDetailsRepo.findByCollegeEmail(principal.getName());
		if (student == null) {
			return ResponseEntity.status(404).body("Student not found.");
		}
		try {
			submissionService.saveProgress(student, dto);
			return ResponseEntity.ok("Progress saved successfully.");
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(500).body("Error saving progress.");
		}
	}

	@PostMapping("/api/exam/{examId}/exit")
	@ResponseBody
	public ResponseEntity<String> saveAndExitApi(@PathVariable Long examId, @RequestBody CodeSaveRequestDTO dto,
			Principal principal) {

		UserDetails student = userDetailsRepo.findByCollegeEmail(principal.getName());
		CodingExam exam = examService.getExamById(examId);

		if (student == null || exam == null) {
			return ResponseEntity.status(404).body("Student or Exam not found.");
		}

		CodingQuestion currentQuestion = questionService.getQuestionById(dto.getQuestionId());
		if (currentQuestion != null) {
			CodingSubmission currentSubmission = submissionService.getSubmissionByStudentAndExamAndQuestion(student,
					exam, currentQuestion);
			if (currentSubmission != null) {
				currentSubmission.setCode(dto.getCode());
				submissionService.saveSubmission(currentSubmission);
			}
		}

		List<CodingSubmission> allSubmissionsForExam = submissionService.findSubmissionsByStudentAndExam(student, exam);
		for (CodingSubmission submission : allSubmissionsForExam) {
			submission.setResultStatus("COMPLETED");
			submission.setSubmittedAt(LocalDateTime.now());
			submissionService.saveSubmission(submission);
		}

		return ResponseEntity.ok("Exam finalized successfully.");
	}

	@GetMapping("/exam/completed")
	public String showExamCompletedPage() {

		return "student/exam-completed";
	}

	@GetMapping("/attended-exams")
	public String showAttendedExams(Model model, @RequestParam(name = "page", defaultValue = "0") int page,
			Principal principal) {

		UserDetails student = userDetailsRepo.findByCollegeEmail(principal.getName());

		int pageSize = 5; // You can adjust this number
		Pageable pageable = PageRequest.of(page, pageSize);

		Page<CodingExam> attendedExamsPage = submissionService.findPaginatedAttendedExams(student, pageable);

		model.addAttribute("attendedExams", attendedExamsPage.getContent());

		model.addAttribute("examPage", attendedExamsPage);
		model.addAttribute("currentPage", page);
		model.addAttribute("totalPages", attendedExamsPage.getTotalPages());

		if (attendedExamsPage.getTotalPages() > 0) {
			int windowSize = 5;
			int startPage = Math.max(0, page - 2);
			int endPage = Math.min(attendedExamsPage.getTotalPages() - 1, page + 2);
			if (page < 2) {
				endPage = Math.min(windowSize - 1, attendedExamsPage.getTotalPages() - 1);
			}
			if (page > attendedExamsPage.getTotalPages() - 3) {
				startPage = Math.max(0, attendedExamsPage.getTotalPages() - windowSize);
			}
			List<Integer> pageNumbers = IntStream.rangeClosed(startPage, endPage).boxed().collect(Collectors.toList());
			model.addAttribute("pageNumbers", pageNumbers);
		}

		return "student/attended-exams";
	}

	@GetMapping("/exam/{examId}/details")
	public String showExamDetails(@PathVariable Long examId, Model model, Principal principal) {

		UserDetails student = userDetailsRepo.findByCollegeEmail(principal.getName());
		CodingExam exam = examService.getExamById(examId);

		if (exam == null) {

			return "redirect:/student/exams";
		}

		List<CodingSubmission> submissions = submissionService.findSubmissionsByStudentAndExam(student, exam);

		int totalMarksObtained = submissions.stream()
				.mapToInt(sub -> sub.getMarksObtained() != null ? sub.getMarksObtained() : 0).sum();

		int totalPossibleMarks = submissions.stream().mapToInt(sub -> sub.getTotalCases() * 10).sum();

		List<LeaderboardEntryDTO> leaderboard = examService.getLeaderboardForExam(examId);

		model.addAttribute("exam", exam);
		model.addAttribute("submissions", submissions);
		model.addAttribute("totalMarksObtained", totalMarksObtained);
		model.addAttribute("totalPossibleMarks", totalPossibleMarks);
		model.addAttribute("leaderboard", leaderboard);

		return "student/exam-details";
	}

	// MCQ EXAM PART STARTS HERE
	// MCQ EXAM PART STARTS HERE
	// *****************************************************************************************************************************************************
	// MCQ EXAM PART STARTS HERE
	// MCQ EXAM PART STARTS HERE
	@GetMapping("/mcq-exams")
	public String showMcqExamList(@RequestParam(defaultValue = "0") int page, Model model) {
		int pageSize = 6;
		Page<McqExam> examPage = mcqExamService.findAllExamsForStudent(page, pageSize);

		model.addAttribute("examPage", examPage);
		model.addAttribute("currentPage", page);
		model.addAttribute("totalPages", examPage.getTotalPages());

		return "student/mcq/mcq-exam-list";
	}

	@GetMapping("/mcq-exam/{examId}/instructions")
	public String showMcqExamInstructions(@PathVariable Long examId, Model model, Principal principal) {

		UserDetails student = userDetailsRepo.findByCollegeEmail(principal.getName());

		Optional<McqExamSubmission> existingSubmission = mcqExamSubmissionRepository
				.findByStudentIdAndExamId(student.getId(), examId);
		if (existingSubmission.isPresent()) {

			return "redirect:/student/are-you-lost";
		}

		McqExam exam = mcqExamService.findExamById(examId);

		if (exam == null || !"ACTIVE".equals(exam.getStatus())) {
			return "redirect:/student/mcq-exams";
		}

		long totalQuestions = mcqQuestionService.countQuestionsByExamId(examId);

		model.addAttribute("exam", exam);
		model.addAttribute("totalQuestions", totalQuestions);

		model.addAttribute("totalMarks", totalQuestions);

		return "student/mcq/mcq-exam-instructions";
	}

	@GetMapping("/mcq-exam/{examId}/start")
	public String startMcqExam(@PathVariable Long examId, Principal principal, Model model) {
		if (principal == null) {

			return "redirect:/signin";
		}

		UserDetails student = userDetailsRepo.findByCollegeEmail(principal.getName());
		if (student == null) {

			return "redirect:/student/";
		}
		Optional<McqExamSubmission> existingSubmission = mcqExamSubmissionRepository
				.findByStudentIdAndExamId(student.getId(), examId);
		if (existingSubmission.isPresent()) {

			return "redirect:/student/are-you-lost";
		}

		McqExamSubmission submission = mcqExamSubmissionService.startExam(examId, student.getId());
		if (submission == null) {

			return "redirect:/student/mcq-exams";
		}

		List<Long> shuffledQuestionIds = submission.getShuffledQuestionIds();

		if (shuffledQuestionIds == null || shuffledQuestionIds.isEmpty()) {

			return "redirect:/student/mcq-exams";
		}
		Long firstQuestionId = shuffledQuestionIds.get(0);
		McqQuestion firstQuestion = mcqQuestionService.findQuestionById(firstQuestionId);

		model.addAttribute("submission", submission);
		model.addAttribute("question", firstQuestion);
		model.addAttribute("exam", submission.getExam());

		model.addAttribute("questionIndex", 0);

		return "student/mcq/mcq-exam-page";
	}

	@PostMapping("/mcq-exam/submit-answer")
	public String submitMcqAnswer(@RequestParam Long submissionId, @RequestParam Long questionId,
			@RequestParam String selectedAnswer, @RequestParam int currentQuestionIndex, Principal principal,
			Model model) {

		McqExamSubmission submission = mcqExamSubmissionService.processAnswer(submissionId, questionId, selectedAnswer);

		List<Long> shuffledQuestionIds = submission.getShuffledQuestionIds();
		int nextQuestionIndex = currentQuestionIndex + 1;

		if (nextQuestionIndex < shuffledQuestionIds.size()) {

			Long nextQuestionId = shuffledQuestionIds.get(nextQuestionIndex);
			McqQuestion nextQuestion = mcqQuestionService.findQuestionById(nextQuestionId);

			model.addAttribute("submission", submission);
			model.addAttribute("question", nextQuestion);
			model.addAttribute("exam", submission.getExam());
			model.addAttribute("questionIndex", nextQuestionIndex);

			return "student/mcq/mcq-exam-page";

		} else {

			mcqExamSubmissionService.completeExam(submissionId);

			return "redirect:/student/mcq-exam/completed";
		}
	}

	@PostMapping("/mcq-exam/exit")
	@ResponseBody
	public ResponseEntity<Void> handleExitExam(@RequestParam Long submissionId) {

		mcqExamSubmissionService.completeExam(submissionId);

		return ResponseEntity.ok().build();
	}

	@GetMapping("/mcq-exam/completed")
	public String showMcqExamCompletedPage() {
		return "student/mcq/mcq-exam-completed";
	}

	@GetMapping("/mcq-exams/attended")
	public String showAttendedExams(@RequestParam(defaultValue = "0") int page, Principal principal, Model model) {
		if (principal == null) {
			return "redirect:/login";
		}
		UserDetails student = userDetailsRepo.findByCollegeEmail(principal.getName());

		int pageSize = 6;
		Page<McqExamSubmission> submissionPage = mcqExamSubmissionService.findAllExamsByStudent(student.getId(), page,
				pageSize);

		model.addAttribute("submissionPage", submissionPage);
		model.addAttribute("currentPage", page);
		model.addAttribute("totalPages", submissionPage.getTotalPages());

		return "student/mcq/attended-mcq-list";
	}

	@GetMapping("/mcq-exam/{examId}/results")
	public String showExamResults(@PathVariable Long examId, Principal principal, Model model) {
		if (principal == null) {
			return "redirect:/login";
		}
		UserDetails student = userDetailsRepo.findByCollegeEmail(principal.getName());

		McqResultView resultView = mcqExamSubmissionService.getExamResults(examId, student.getId());

		if (resultView == null) {

			return "redirect:/student/mcq-exams/attended";
		}

		model.addAttribute("resultView", resultView);
		return "student/mcq/mcq-result-details";
	}

	@GetMapping("/are-you-lost")
	public String showAreYouLostPage() {

		return "error/are-you-lost";
	}
}
