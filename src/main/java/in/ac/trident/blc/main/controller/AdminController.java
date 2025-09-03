package in.ac.trident.blc.main.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import in.ac.trident.blc.main.model.AcademicYear;
import in.ac.trident.blc.main.model.Alumni;
import in.ac.trident.blc.main.model.Event;
import in.ac.trident.blc.main.model.EventRegistrationDetails;
import in.ac.trident.blc.main.model.PhotoGallery;
import in.ac.trident.blc.main.model.Team;
import in.ac.trident.blc.main.model.UserDetails;
import in.ac.trident.blc.main.model.codingexam.CodingExam;
import in.ac.trident.blc.main.model.codingexam.CodingQuestion;
import in.ac.trident.blc.main.model.codingexam.CodingTestCase;
import in.ac.trident.blc.main.model.mcqexam.McqExam;
import in.ac.trident.blc.main.model.mcqexam.McqQuestion;
import in.ac.trident.blc.main.service.AcademicYearService;
import in.ac.trident.blc.main.service.AlumniService;
import in.ac.trident.blc.main.service.EventRegistrationDetailsService;
import in.ac.trident.blc.main.service.EventService;
import in.ac.trident.blc.main.service.ExportService;
import in.ac.trident.blc.main.service.PhotoGalleryService;
import in.ac.trident.blc.main.service.TeamService;
import in.ac.trident.blc.main.service.UserService;
import in.ac.trident.blc.main.service.codingexam.CodingExamService;
import in.ac.trident.blc.main.service.codingexam.CodingQuestionService;
import in.ac.trident.blc.main.service.codingexam.CodingSubmissionService;
import in.ac.trident.blc.main.service.codingexam.CodingTestCaseService;
import in.ac.trident.blc.main.service.mcqexam.McqExamService;
import in.ac.trident.blc.main.service.mcqexam.McqQuestionService;
import jakarta.servlet.http.HttpServletResponse;

@Controller
@RequestMapping("/admin")
public class AdminController {

	@Autowired
	private in.ac.trident.blc.main.service.UserDetailsService userDetailsService;
	@Autowired
	private AcademicYearService academicYearService;
	@Autowired
	private EventService eventService;
	@Autowired
	private PhotoGalleryService photoGalleryService;
	@Autowired
	private TeamService teamService;
	@Autowired
	private AlumniService alumniService;
	@Autowired
	private UserService userService;
	@Autowired
	private ExportService exportService;
	@Autowired
	private EventRegistrationDetailsService eventRegistrationDetailsService;
	@Autowired
	private CodingExamService examService;

	@Autowired
	private CodingQuestionService questionService;
	@Autowired
	private CodingTestCaseService testCaseService;
	@Autowired
	private CodingSubmissionService submissionService;

	@Autowired
	private McqExamService mcqExamService;
	@Autowired
	private McqQuestionService mcqQuestionService;

	@GetMapping("/")
	public String openHomePage() {

		return "admin/dashboard";
	}

	@GetMapping("/students")
	public String openStudentsPage(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size, @RequestParam(required = false) String det, Model model) {

		Page<UserDetails> studentsPage;

		if (det == null || det.trim().isEmpty()) {
			studentsPage = userDetailsService.getStudentsByRoleWithPagination("ROLE_STUDENT", page, size);
		} else {
			studentsPage = userDetailsService.searchStudentsByNameOrRegNo(det.trim(), page, size);
			model.addAttribute("searchValue", det);
		}

		model.addAttribute("studentsPage", studentsPage);
		model.addAttribute("totalStudents", studentsPage.getTotalElements());
		model.addAttribute("students", studentsPage.getContent());

		List<UserDetails> admins = userDetailsService.getAllAdmins();
		model.addAttribute("admins", admins);

		return "admin/students";
	}

	@GetMapping("/changeStudentStatus/{id}")
	public String changeStudentStatus(@PathVariable int id, RedirectAttributes ra) {
		Boolean changeStatus = userDetailsService.changeStudentStatus(id);
		if (changeStatus) {
			ra.addFlashAttribute("successMsg", "Status Changed Succesfully");
		} else {
			ra.addFlashAttribute("errorMsg", "Status Changing Failed");
		}
		return "redirect:/admin/students";
	}

	@GetMapping("/approveStudents")
	public String openApproveStudentsPage(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size, Model model) {

		Page<UserDetails> inactivePage = userDetailsService.getInActiveStudentsByRoleWithPagination("ROLE_STUDENT",
				page, size);
		model.addAttribute("studentsPage", inactivePage);
		model.addAttribute("totalStudents", inactivePage.getTotalElements());
		model.addAttribute("students", inactivePage.getContent());

		return "admin/approve-students";
	}

	@GetMapping("/changeApproveStudentStatus/{id}")
	public String changeApproveStudentStatus(@PathVariable int id, RedirectAttributes ra) {
		Boolean changeStatus = userDetailsService.changeStudentApproveStatus(id);
		if (changeStatus) {
			ra.addFlashAttribute("successMsg", "Status Changed Succesfully");
		} else {
			ra.addFlashAttribute("errorMsg", "Status Changing Failed");
		}
		return "redirect:/admin/approveStudents";
	}

	@GetMapping("/deleteStudent/{id}")
	public String deleteStudent(@PathVariable int id, RedirectAttributes ra) {
		Boolean changeStatus = userDetailsService.deleteStudent(id);
		if (changeStatus) {
			ra.addFlashAttribute("successMsg", "Student Deleted Succesfully");
		} else {
			ra.addFlashAttribute("errorMsg", "Student Delete Failed");
		}
		return "redirect:/admin/approveStudents";
	}

	@GetMapping("/openEditStudent/{id}")
	public String openEditStudent(@PathVariable int id, RedirectAttributes ra, Model model) {
		UserDetails user = userDetailsService.getUserDetailsById(id);
		if (ObjectUtils.isEmpty(user)) {
			ra.addFlashAttribute("errorMsg", "Status Changing Failed");
			return "redirect:/admin/students";
		} else {
			List<AcademicYear> academicYears = academicYearService.getActiveAcademicYears();
			model.addAttribute("academicYears", academicYears);
			model.addAttribute("student", user);

		}
		return "admin/edit-student";
	}

	@PostMapping("/updateStudentProcess")
	public String updateEditStudent(@ModelAttribute UserDetails userDetails, RedirectAttributes ra,
			@RequestParam("image") MultipartFile file) {

		UserDetails updateStudent = userDetailsService.updateStudent(userDetails, file);
		if (updateStudent == null) {
			ra.addFlashAttribute("errorMsg", "Student Update Failed");
		} else {
			ra.addFlashAttribute("successMsg", "Student Update Succesfully");
		}

		return "redirect:/admin/openEditStudent/" + updateStudent.getId();
	}

	@GetMapping("/events")
	public String openEventsPage(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "5") int size,
			@RequestParam(required = false) String det, Model model) {
		Page<Event> eventsPage;
		if (det == null || det.trim().isEmpty()) {
			Page<Event> eventsPages = eventService.getPaginatedEvents(page, size);
			model.addAttribute("events", eventsPages.getContent());
			model.addAttribute("eventsPage", eventsPages);
		} else {
			eventsPage = eventService.searchEventsByTitle(det.trim(), page, size);
			model.addAttribute("events", eventsPage.getContent());
			model.addAttribute("eventsPage", eventsPage);
			model.addAttribute("det", det.trim());
		}
		return "admin/manage-events";
	}

	@InitBinder
	public void initBinder(WebDataBinder binder) {
		binder.setDisallowedFields("headImage", "eventImages");
	}

	@PostMapping("/saveEvent")
	public String saveEvent(@ModelAttribute Event event, @RequestParam("headImage") MultipartFile headImage,
			@RequestParam("eventImages") MultipartFile[] eventImages, RedirectAttributes ra) {
		Event savedEvent = eventService.saveEvent(event, headImage, eventImages);
		if (savedEvent == null) {
			ra.addFlashAttribute("errorMsg", "Event Saving Failed");
		} else {
			ra.addFlashAttribute("successMsg", "Event Saved Succesfully");
		}
		return "redirect:/admin/events";
	}

	@GetMapping("/deleteEvent/{id}")
	public String deleteEvent(@PathVariable Integer id, RedirectAttributes ra) {
		Boolean status = eventService.deleteEvent(id);
		if (status) {
			ra.addFlashAttribute("successMsg", "Event Deleted Succesfully");
		} else {
			ra.addFlashAttribute("errorMsg", "Event Delete Failed");
		}
		return "redirect:/admin/events";
	}

	@GetMapping("/editEvent/{id}")
	public String openEditEventPage(@PathVariable Integer id, Model model) {
		Event event = eventService.getEventById(id);
		model.addAttribute("event", event);
		return "admin/edit-event";
	}

	@PostMapping("/updateEvent")
	public String updateEvent(@ModelAttribute Event event, @RequestParam("headImage") MultipartFile headImage,
			@RequestParam("eventImages") MultipartFile[] eventImages, RedirectAttributes ra) {
		boolean updated = eventService.updateEvent(event, headImage, eventImages);

		if (updated) {
			ra.addFlashAttribute("successMsg", "Event Updated Successfully");
		} else {
			ra.addFlashAttribute("errorMsg", "Event Update Failed");
		}
		return "redirect:/admin/editEvent/" + event.getId();

	}

	@GetMapping("/openEventAttendancePage/{eventId}")
	public String openAttendancePage(@PathVariable Integer eventId, Model model) {
		Event event = eventService.getEventById(eventId);
		List<EventRegistrationDetails> registrations = eventRegistrationDetailsService
				.getRegistrationsByEvent(event.getId());

		model.addAttribute("event", event);
		model.addAttribute("registrations", registrations);

		return "admin/event-attendance";
	}

	@PostMapping("/markAttendance/{registrationId}")
	public String markAttendance(@PathVariable Integer registrationId, @RequestParam("status") boolean status,
			@RequestParam("eventId") Integer eventId) {
		eventRegistrationDetailsService.updateAttendance(registrationId, status);
		return "redirect:/admin/openEventAttendancePage/" + eventId;
	}

	@GetMapping("/downloadAllEventsPDF")
	public void downloadAllEventsPDF(HttpServletResponse response) {
		exportService.exportAllEventsToPdf(response);
	}

	@GetMapping("/downloadAllEventsExcel")
	public void downloadAllEventsExcel(HttpServletResponse response) {
		exportService.exportAllEventsToExcel(response);
	}

	@GetMapping("/downloadEventListPdf/{eventId}")
	public void downloadEventPdf(@PathVariable Integer eventId, HttpServletResponse response) {
		eventService.downloadEventRegistrationsPdf(eventId, response);
	}

	@GetMapping("/downloadEventListExcel/{eventId}")
	public void downloadEventExcel(@PathVariable Integer eventId, HttpServletResponse response) {
		eventService.exportEventRegistrationsToExcelById(eventId, response);
	}

	@GetMapping("/downloadEventListPdfAtt/{eventId}")
	public void downloadEventPdfAtt(@PathVariable Integer eventId, HttpServletResponse response) {
		eventService.downloadEventRegistrationsPdfAtt(eventId, response);
	}

	@GetMapping("/downloadEventListExcelAtt/{eventId}")
	public void downloadEventExcelAtt(@PathVariable Integer eventId, HttpServletResponse response) {
		eventService.exportEventRegistrationsToExcelByIdAtt(eventId, response);
	}

	@GetMapping("/gallery")
	public String openGalleryPage(@RequestParam(defaultValue = "0") int page, Model model) {
		Page<PhotoGallery> galleryPage = photoGalleryService.getPaginatedGalleryImages(page, 9); // 9 images per page
		model.addAttribute("galleryPage", galleryPage);
		model.addAttribute("galleryImages", galleryPage.getContent());
		return "admin/manage-gallery";
	}

	@PostMapping("/uploadGallery")
	public String uploadGallery(@RequestParam("galleryImages") MultipartFile[] galleryImages, RedirectAttributes ra) {
		Boolean status = photoGalleryService.uploadGalleryImages(galleryImages);
		if (status) {
			ra.addFlashAttribute("successMsg", "Image(s) Uploaded Successfully");
		} else {
			ra.addFlashAttribute("errorMsg", "Image(s) Upload Failed");
		}
		return "redirect:/admin/gallery";

	}

	@PostMapping("/deleteGallery/{id}")
	public String uploadGallery(@PathVariable Integer id) {
		photoGalleryService.deleteImageById(id);

		return "redirect:/admin/gallery";

	}

	@GetMapping("/team")
	public String openTeamPage(Model model) {
		List<Team> teamList = teamService.getAllTeam();
		model.addAttribute("teamList", teamList);
		return "admin/manage-team";
	}

	@PostMapping("/saveTeam")
	public String saveTeam(@ModelAttribute Team team, @RequestParam("imageFile") MultipartFile image,
			RedirectAttributes ra) {
		boolean result = teamService.saveTeam(team, image);
		if (result) {
			ra.addFlashAttribute("successMsg", "Team Member Added Successfully");
		} else {
			ra.addFlashAttribute("errorMsg", "Failed to Add Team Member");
		}
		return "redirect:/admin/team";
	}

	@GetMapping("/deleteTeam/{id}")
	public String deleteTeam(@PathVariable Integer id, RedirectAttributes ra) {
		teamService.deleteTeam(id);
		try {
			teamService.deleteTeam(id);
			ra.addFlashAttribute("successMsg", "Team Member deleted successfully.");
		} catch (Exception e) {
			ra.addFlashAttribute("errorMsg", "Failed to delete team member.");
		}
		return "redirect:/admin/team";
	}

	@GetMapping("/editTeamPage/{id}")
	public String openEditTeamPage(@PathVariable Integer id, Model model) {
		Team team = teamService.getTeamDetailsById(id);
		model.addAttribute("team", team);
		return "admin/edit-team";
	}

	@PostMapping("/updateTeam")
	public String updateTeam(@ModelAttribute Team team, RedirectAttributes ra,
			@RequestParam("imageFile") MultipartFile image) {
		boolean result = teamService.updateTeam(team, image);
		if (result) {
			ra.addFlashAttribute("successMsg", "Team Member Update Successfully");
		} else {
			ra.addFlashAttribute("errorMsg", "Failed to Update Team Member");
		}
		return "redirect:/admin/editTeamPage/" + team.getId();
	}

	@GetMapping("/alumni")
	public String openManageAlumniPage(@RequestParam(defaultValue = "0") int page, Model model) {
		Page<Alumni> alumniPage = alumniService.getPaginatedAlumni(page, 3);
		model.addAttribute("alumniPage", alumniPage);
		model.addAttribute("alumniList", alumniPage.getContent());
		return "admin/manage-alumni";
	}

	@PostMapping("/saveAlumni")
	public String saveAlumni(@ModelAttribute Alumni alumni, RedirectAttributes ra,
			@RequestParam("imageFile") MultipartFile image) {
		boolean result = alumniService.saveAlumni(alumni, image);
		if (result) {
			ra.addFlashAttribute("successMsg", "Alumni Details Added Successfully");
		} else {
			ra.addFlashAttribute("errorMsg", "Failed to Add Alumni Details");
		}
		return "redirect:/admin/alumni";
	}

	@PostMapping("/deleteAlumni/{id}")
	public String deleteAlumni(@PathVariable Integer id, RedirectAttributes ra) {

		try {
			alumniService.deleteAlumni(id);
			ra.addFlashAttribute("successMsg", "Alumni Details Deleted Successfully");
		} catch (Exception e) {
			ra.addFlashAttribute("errorMsg", "Failed to Delete Alumni Details");
		}
		return "redirect:/admin/alumni";
	}

	@GetMapping("/editAlumni/{id}")
	public String openEditAlumiPage(@PathVariable Integer id, Model model) {
		Alumni alumni = alumniService.getAlumniById(id);
		model.addAttribute("alumni", alumni);
		return "admin/edit-alumni";
	}

	@PostMapping("/updateAlumni")
	public String updateAlumni(@ModelAttribute Alumni alumni, RedirectAttributes ra,
			@RequestParam("imageFile") MultipartFile image) {
		boolean result = alumniService.updateAlumni(alumni, image);
		if (result) {
			ra.addFlashAttribute("successMsg", "Alumni Details Update Successfully");
		} else {
			ra.addFlashAttribute("errorMsg", "Failed to Update Alumni Details");
		}
		return "redirect:/admin/editAlumni/" + alumni.getId();
	}

	@GetMapping("/academicYear")
	public String openManageAcademicYearPage(@RequestParam(defaultValue = "0") int page, Model model) {
		Page<AcademicYear> yearPage = academicYearService.getAllAcademicYearsPaginated(page, 10); // 5 per page
		model.addAttribute("yearPage", yearPage);
		model.addAttribute("yearList", yearPage.getContent());

		List<AcademicYear> activeAcademicYear = academicYearService.getActiveAcademicYears();
		model.addAttribute("activeAcademicYear", activeAcademicYear);

		return "admin/manage-academicYear";
	}

	@PostMapping("/saveAcademicYear")
	public String saveAcademicYear(@ModelAttribute AcademicYear academicYear, RedirectAttributes ra) {
		AcademicYear savedAcademicYear = academicYearService.saveAcademicYear(academicYear);
		if (savedAcademicYear != null) {
			ra.addFlashAttribute("successMsg", "Academic Year Saved Successfully");
		} else {
			ra.addFlashAttribute("errorMsg", "Failed to Save Academic Year");
		}
		return "redirect:/admin/academicYear";
	}

	@GetMapping("/changeStatus/{id}")
	public String saveAcademicYear(@PathVariable Integer id) {
		academicYearService.changeStatus(id);
		return "redirect:/admin/academicYear";
	}

	@PostMapping("/updateCurrentYear")
	public String updateCurrentYear(@RequestParam("selectedAcademicYear") String academicYear,
			@RequestParam("newCurrentYear") String newCurrentYear, RedirectAttributes ra) {

		try {
			List<UserDetails> users = userDetailsService.getAllStudentByAcademicYear(academicYear);

			if (users == null || users.isEmpty()) {
				ra.addFlashAttribute("errorMsg", "No students found for the selected academic year.");
				return "redirect:/admin/academicYear";
			}

			for (UserDetails user : users) {
				user.setCurrentYear(newCurrentYear);
			}

			userDetailsService.saveAll(users);
			ra.addFlashAttribute("successMsg", "Current year updated successfully for students of " + academicYear);

		} catch (Exception e) {
			e.printStackTrace();
			ra.addFlashAttribute("errorMsg", "Failed to update current year.");
		}

		return "redirect:/admin/academicYear";
	}

	@GetMapping("/profile/{id}")
	public String openProfilePage(@PathVariable Integer id, Model model) {
		UserDetails currentAdmin = userDetailsService.getUserDetailsById(id);
		model.addAttribute("admin", currentAdmin);
		return "admin/profile";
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
		return "redirect:/admin/profile/" + userDetails.getId();
	}

	@PostMapping("/changePassword")
	public String updateProfilePassword(@RequestParam("id") Integer id, @RequestParam("newPassword") String password,
			RedirectAttributes ra) {
		UserDetails currentAdmin = userDetailsService.getUserDetailsById(id);
		Boolean status = userDetailsService.updateProfilePassword(currentAdmin, password);
		if (status) {
			ra.addFlashAttribute("successMsg", "Password updated successfully");
		} else {
			ra.addFlashAttribute("errorMsg", "Password updating Failed");
		}
		return "redirect:/admin/profile/" + id;
	}

	@GetMapping("/downloadD")
	public String openDownloadPage(Model model) {
		List<AcademicYear> academicYears = academicYearService.getAllAcademicYears();
		model.addAttribute("academicYears", academicYears);

		return "admin/download-list";
	}

	@PostMapping("/exportUsers")
	public void exportUsers(@RequestParam(required = false) String role,
			@RequestParam(required = false) String academicYear,
			@RequestParam(required = false) String branchAndSection, @RequestParam(required = false) String sortOrder,
			@RequestParam(required = false) String sortBy,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
			@RequestParam List<String> fields, @RequestParam String format, HttpServletResponse response) {
		Sort.Direction direction = "desc".equalsIgnoreCase(sortOrder) ? Sort.Direction.DESC : Sort.Direction.ASC;
		String sortField = (sortBy != null && !sortBy.isEmpty()) ? sortBy : "name";

		Sort sort = Sort.by(direction, sortField);

		if (fields.contains("all")) {
			fields = List.of("name", "email", "collegeEmail", "registrationNumber", "academicYear", "branchAndSection",
					"currentYear", "contactNumber", "whatsappNumber", "profileImage", "bio");
		}

		List<UserDetails> users = userService.getFilteredUsers(role, academicYear, branchAndSection, fromDate, toDate,
				sort);

		if ("excel".equalsIgnoreCase(format)) {
			exportService.exportToExcel(users, fields, response);
		} else {
			exportService.exportToPdf(users, fields, response);
		}
	}

	// Coding Exam Code Starts Here
	// ***********************************************************************************************

	@GetMapping("/coding/exams")
	public String viewAllExams(@RequestParam(defaultValue = "0") int page, Model model) {
		int pageSize = 5;
		Page<CodingExam> examPage = examService.getAllExamsPaginated(page, pageSize);

		model.addAttribute("exams", examPage.getContent()); // The list of exams for the current page
		model.addAttribute("currentPage", page);
		model.addAttribute("totalPages", examPage.getTotalPages());
		model.addAttribute("newExam", new CodingExam());

		return "admin/coding/exams";
	}

	@PostMapping("/coding/exam")
	public String createExam(@ModelAttribute("newExam") CodingExam exam) {
		examService.createExam(exam);
		return "redirect:/admin/coding/exams";
	}

	@PostMapping("/coding/exam/delete/{id}")
	public String deleteExam(@PathVariable Long id) {
		examService.deleteExam(id);

		return "redirect:/admin/coding/exams";
	}

	@GetMapping("/coding/exam/edit/{id}")
	public String showEditExamForm(@PathVariable Long id, Model model) {
		CodingExam exam = examService.getExamById(id);
		if (exam == null) {
			// Handle case where exam is not found
			return "redirect:/admin/coding/exams";
		}
		model.addAttribute("exam", exam);
		return "admin/coding/edit-exam"; // We will create this new HTML file
	}

	@PostMapping("/coding/exam/update/{id}")
	public String updateExam(@PathVariable Long id, @ModelAttribute("exam") CodingExam exam) {
		exam.setId(id);
		examService.updateExam(exam);
		return "redirect:/admin/coding/exams";
	}

	@GetMapping("/coding/exam/{examId}/questions")
	public String viewQuestionsForExam(@PathVariable Long examId, Model model) {
		CodingExam exam = examService.getExamById(examId);
		List<CodingQuestion> questions = questionService.getQuestionsByExamId(examId);
		model.addAttribute("exam", exam);
		model.addAttribute("questions", questions);
		model.addAttribute("newQuestion", new CodingQuestion());
		return "admin/coding/questions";
	}

	// 🔷 Add a new question to an exam
	@PostMapping("/coding/exam/{examId}/question")
	public String createQuestion(@PathVariable Long examId, @ModelAttribute("newQuestion") CodingQuestion question) {
		CodingExam exam = examService.getExamById(examId);
		question.setExam(exam);
		questionService.createQuestion(question);
		return "redirect:/admin/coding/exam/" + examId + "/questions";
	}

	@PostMapping("/coding/question/delete/{questionId}")
	public String deleteQuestion(@PathVariable Long questionId) {

		CodingQuestion question = questionService.getQuestionById(questionId);
		if (question == null) {

			return "redirect:/admin/coding/exams";
		}
		Long examId = question.getExam().getId();
		questionService.deleteQuestion(questionId);

		return "redirect:/admin/coding/exam/" + examId + "/questions";
	}

	@GetMapping("/coding/question/edit/{questionId}")
	public String showEditQuestionForm(@PathVariable Long questionId, Model model) {
		CodingQuestion question = questionService.getQuestionById(questionId);
		if (question == null) {
			return "redirect:/admin/coding/exams";
		}

		model.addAttribute("question", question);
		return "admin/coding/edit-question";
	}

	@PostMapping("/coding/question/update/{questionId}")
	public String updateQuestion(@PathVariable Long questionId, @ModelAttribute("question") CodingQuestion question) {
		question.setId(questionId);
		CodingQuestion existingQuestion = questionService.getQuestionById(questionId);
		question.setExam(existingQuestion.getExam());
		questionService.updateQuestion(question);
		return "redirect:/admin/coding/exam/" + question.getExam().getId() + "/questions";
	}

	@GetMapping("/coding/question/{questionId}/testcases")
	public String viewTestCasesForQuestion(@PathVariable Long questionId, Model model) {
		CodingQuestion question = questionService.getQuestionById(questionId);
		if (question == null) {
			return "redirect:/admin/coding/exams";
		}

		List<CodingTestCase> testCases = testCaseService.getTestCasesByQuestionId(questionId);

		model.addAttribute("question", question);
		model.addAttribute("testCases", testCases);
		model.addAttribute("newTestCase", new CodingTestCase());

		return "admin/coding/testcases";
	}

	@PostMapping("/coding/question/{questionId}/testcase/add")
	public String addTestCaseToQuestion(@PathVariable Long questionId,
			@ModelAttribute("newTestCase") CodingTestCase testCase) {

		CodingQuestion question = questionService.getQuestionById(questionId);
		testCase.setQuestion(question);
		testCaseService.saveTestCase(testCase);
		return "redirect:/admin/coding/question/" + questionId + "/testcases";
	}

	@PostMapping("/coding/testcase/{testCaseId}/delete")
	public String deleteTestCase(@PathVariable Long testCaseId) {

		CodingTestCase testCase = testCaseService.getTestCaseById(testCaseId);
		if (testCase == null) {

			return "redirect:/admin/coding/exams";
		}
		Long questionId = testCase.getQuestion().getId();

		testCaseService.deleteTestCaseById(testCaseId);

		return "redirect:/admin/coding/question/" + questionId + "/testcases";
	}

	@GetMapping("/coding/testcase/{testCaseId}/edit")
	public String showEditTestCaseForm(@PathVariable Long testCaseId, Model model) {

		CodingTestCase testCase = testCaseService.getTestCaseById(testCaseId);
		if (testCase == null) {

			return "redirect:/admin/coding/exams";
		}

		model.addAttribute("testCase", testCase);

		return "admin/coding/edit-testcase";
	}

	@PostMapping("/coding/testcase/{testCaseId}/update")
	public String updateTestCase(@PathVariable Long testCaseId,
			@ModelAttribute("testCase") CodingTestCase updatedTestCase) {

		updatedTestCase.setId(testCaseId);

		CodingTestCase originalTestCase = testCaseService.getTestCaseById(testCaseId);
		if (originalTestCase != null) {
			updatedTestCase.setQuestion(originalTestCase.getQuestion());
		} else {
			return "redirect:/admin/coding/exams";
		}
		testCaseService.updateTestCase(updatedTestCase);

		return "redirect:/admin/coding/question/" + updatedTestCase.getQuestion().getId() + "/testcases";
	}

	// MCQ EXAM STARTS HERE
	@GetMapping("/mcq/manage-exams")
	public String showManageExamsPage(@RequestParam(defaultValue = "0") int page, Model model) {
		int pageSize = 5;
		Page<McqExam> examPage = mcqExamService.findAllExams(page, pageSize);

		model.addAttribute("mcqExam", new McqExam());
		model.addAttribute("examPage", examPage);
		model.addAttribute("currentPage", page);
		model.addAttribute("totalPages", examPage.getTotalPages());

		return "admin/mcq/create-mcq-exam";
	}

	@PostMapping("/mcq/create-exam")
	public String handleCreateExamForm(@ModelAttribute("mcqExam") McqExam mcqExam,
			RedirectAttributes redirectAttributes) {
		// Validation
		if (mcqExam.getTitle() == null || mcqExam.getTitle().trim().isEmpty()) {
			redirectAttributes.addFlashAttribute("errorMessage", "Exam title cannot be empty.");
			return "redirect:/admin/mcq/manage-exams";
		}
		if (mcqExam.getDurationInMinutes() <= 0) {
			redirectAttributes.addFlashAttribute("errorMessage", "Duration must be a positive number.");
			return "redirect:/admin/mcq/manage-exams";
		}

		mcqExam.setStatus("INACTIVE");
		mcqExamService.createExam(mcqExam);

		redirectAttributes.addFlashAttribute("successMessage", "Exam created successfully!");
		return "redirect:/admin/mcq/manage-exams";
	}

	@GetMapping("/mcq/exam/{id}/edit")
	public String editExam(@PathVariable Long id, Model model) {
		McqExam exam = mcqExamService.findExamById(id);
		if (exam == null) {

			return "redirect:/admin/mcq/manage-exams";
		}
		model.addAttribute("mcqExam", exam);
		return "admin/mcq/edit-mcq-exam";
	}

	@PostMapping("/mcq/exam/update")
	public String updateExam(@ModelAttribute("mcqExam") McqExam examFromForm, RedirectAttributes redirectAttributes) {

		McqExam originalExam = mcqExamService.findExamById(examFromForm.getId());
		if (originalExam == null) {
			redirectAttributes.addFlashAttribute("errorMsg", "Exam not found, update failed!");
			return "redirect:/admin/mcq/manage-exams";
		}

		originalExam.setTitle(examFromForm.getTitle());
		originalExam.setDescription(examFromForm.getDescription());
		originalExam.setDurationInMinutes(examFromForm.getDurationInMinutes());
		originalExam.setStatus(examFromForm.getStatus());

		McqExam updatedExam = mcqExamService.updateExam(originalExam);

		if (updatedExam != null) {
			redirectAttributes.addFlashAttribute("successMsg", "Exam Edited successfully!");
		} else {
			redirectAttributes.addFlashAttribute("errorMsg", "Exam Edited Failed!");
		}

		return "redirect:/admin/mcq/manage-exams";
	}

	@PostMapping("/mcq/exam/{id}/delete")
	public String deleteExam(@PathVariable Long id, RedirectAttributes redirectAttributes) {
		mcqExamService.deleteExamById(id);
		redirectAttributes.addFlashAttribute("successMsg", "Exam deleted successfully!");
		return "redirect:/admin/mcq/manage-exams"; // Placeholder
	}

	@GetMapping("/mcq/exam/{examId}/manage-questions")
	public String showManageQuestionsPage(@PathVariable Long examId, @RequestParam(defaultValue = "0") int page,
			Model model) {

		McqExam exam = mcqExamService.findExamById(examId);
		if (exam == null) {

			return "redirect:/admin/mcq/manage-exams";
		}
		int pageSize = 10;
		Page<McqQuestion> questionPage = mcqQuestionService.findQuestionsByExamId(examId, page, pageSize);

		model.addAttribute("exam", exam);
		model.addAttribute("newQuestion", new McqQuestion()); // For the "add question" form
		model.addAttribute("questionPage", questionPage); // For the list and pagination
		model.addAttribute("currentPage", page);
		model.addAttribute("totalPages", questionPage.getTotalPages());

		return "admin/mcq/add-mcq-questions"; // Returns the add_mcq_questions.html page
	}

	@PostMapping("/mcq/exam/{examId}/add-question")
	public String handleAddQuestionForm(@PathVariable Long examId,
			@ModelAttribute("newQuestion") McqQuestion newQuestion, RedirectAttributes redirectAttributes) {

		McqExam exam = mcqExamService.findExamById(examId);
		if (exam == null) {
			redirectAttributes.addFlashAttribute("errorMessage", "Cannot add question: Exam not found.");
			return "redirect:/admin/mcq/manage-exams";
		}

		newQuestion.setExam(exam);

		mcqQuestionService.createQuestion(newQuestion);

		redirectAttributes.addFlashAttribute("successMessage", "Question added successfully!");

		return "redirect:/admin/mcq/exam/" + examId + "/manage-questions";
	}

	@GetMapping("/mcq/question/{questionId}/edit")
	public String showEditMcqQuestionForm(@PathVariable Long questionId, Model model) {
		McqQuestion question = mcqQuestionService.findQuestionById(questionId);
		if (question == null) {

			return "redirect:/admin/mcq/manage-exams";
		}
		model.addAttribute("question", question);

		model.addAttribute("exam", question.getExam());
		return "admin/mcq/edit-mcq-question";
	}

	@PostMapping("/mcq/question/{id}/update")
	public String handleUpdateQuestionForm(@PathVariable Long id, @ModelAttribute("question") McqQuestion question,
			RedirectAttributes redirectAttributes) {

		McqQuestion originalQuestion = mcqQuestionService.findQuestionById(id);
		if (originalQuestion == null) {
			redirectAttributes.addFlashAttribute("errorMessage", "Question not found.");
			return "redirect:/admin/mcq/manage-exams";
		}
		question.setExam(originalQuestion.getExam());

		mcqQuestionService.updateQuestion(question);
		redirectAttributes.addFlashAttribute("successMessage", "Question updated successfully!");

		return "redirect:/admin/mcq/exam/" + originalQuestion.getExam().getId() + "/manage-questions";
	}

	@PostMapping("/mcq/question/{id}/delete")
	public String handleDeleteQuestion(@PathVariable Long id, RedirectAttributes redirectAttributes) {

		McqQuestion question = mcqQuestionService.findQuestionById(id);
		if (question == null) {
			redirectAttributes.addFlashAttribute("errorMessage", "Question not found.");
			return "redirect:/admin/mcq/manage-exams";
		}

		Long examId = question.getExam().getId();
		mcqQuestionService.deleteQuestionById(id);
		redirectAttributes.addFlashAttribute("successMessage", "Question deleted successfully!");

		return "redirect:/admin/mcq/exam/" + examId + "/manage-questions";
	}
}
