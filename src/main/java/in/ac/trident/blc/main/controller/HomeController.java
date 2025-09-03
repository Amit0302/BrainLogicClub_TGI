package in.ac.trident.blc.main.controller;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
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
import in.ac.trident.blc.main.service.AcademicYearService;
import in.ac.trident.blc.main.service.AlumniService;
import in.ac.trident.blc.main.service.EventRegistrationDetailsService;
import in.ac.trident.blc.main.service.EventService;
import in.ac.trident.blc.main.service.PhotoGalleryService;
import in.ac.trident.blc.main.service.TeamService;
import in.ac.trident.blc.main.service.UserDetailsService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
public class HomeController {
	@Autowired
	private UserDetailsService userDetailsService;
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
	private EventRegistrationDetailsService eventRegistrationDetailsService;

	@Value("${web3forms.api.key}")
	private String web3FormsApiKey;

	@GetMapping("/")
	public String openHomePage(Model model) {

		Page<Event> eventsPage = eventService.getPaginatedEvents(0, 4);
		model.addAttribute("events", eventsPage.getContent());

		List<Team> teamList = teamService.getAllTeam();
		model.addAttribute("teamList", teamList);

		List<Alumni> alumniList = alumniService.getAllAlumniDesc();
		model.addAttribute("alumniList", alumniList);

		model.addAttribute("web3FormsApiKey", web3FormsApiKey);

		return "index";
	}

	@GetMapping("/about")
	public String openAboutPage() {
		return "about";
	}

	@GetMapping("/gallery")
	public String openGalleryPage(@RequestParam(defaultValue = "0") int page, Model model) {
		Page<PhotoGallery> galleryPage = photoGalleryService.getPaginatedGalleryImages(page, 9);
		model.addAttribute("galleryPage", galleryPage);
		model.addAttribute("galleryImages", galleryPage.getContent());
		return "gallery";
	}

	@GetMapping("/event")
	public String openEventPage(@RequestParam(defaultValue = "0") int page, @RequestParam(required = false) String det,
			Model model) {
		Page<Event> eventsPage;
		if (det == null || det.trim().isEmpty()) {

			eventsPage = eventService.getPaginatedEvents(page, 8);

			model.addAttribute("events", eventsPage.getContent());
			model.addAttribute("eventsPage", eventsPage);
		} else {
			eventsPage = eventService.searchEventsByTitle(det.trim(), page, 4);
			model.addAttribute("events", eventsPage.getContent());
			model.addAttribute("eventsPage", eventsPage);
			model.addAttribute("det", det.trim());
		}
		return "event";
	}

	@GetMapping("/viewEvent/{id}")
	public String openEventDetailsPage(Model model, @PathVariable Integer id, Principal principal) {
		Event event = eventService.getEventById(id);
		model.addAttribute("event", event);
		boolean isRegistered = false;
		UserDetails currentUser = null;

		if (principal != null) {
			currentUser = userDetailsService.getUserDetailsByCollegeEmail(principal.getName());
			isRegistered = eventRegistrationDetailsService.existsByEventAndUser(event, currentUser);
		}

		model.addAttribute("registered", isRegistered);
		return "view-event";
	}

	@PostMapping("/registerEventAsMember")
	public String registerEventAsMember(@RequestParam("eventId") Integer eventId, Principal principal,
			RedirectAttributes ra) {
		Event event = eventService.getEventById(eventId);
		UserDetails user = userDetailsService.getUserDetailsByCollegeEmail(principal.getName());

		boolean alreadyRegistered = eventRegistrationDetailsService.existsByEventAndUser(event, user);
		if (!alreadyRegistered) {
			EventRegistrationDetails registration = new EventRegistrationDetails();
			registration.setEvent(event);
			registration.setRegisteredUser(user);
			registration.setName(user.getName());
			registration.setEmail(user.getEmail());
			registration.setCollegeEmail(user.getCollegeEmail());
			registration.setRegistrationNumber(user.getRegistrationNumber());
			registration.setAcademicYear(user.getAcademicYear());
			registration.setBranchAndSection(user.getBranchAndSection());
			registration.setContactNumber(user.getContactNumber());
			registration.setRegisteredMember(true);
			registration.setRegistrationDate(LocalDateTime.now());
			registration.setAttendance(false);

			eventRegistrationDetailsService.save(registration);
			ra.addFlashAttribute("successMsg", "Event Registration Successful");
			return "redirect:/viewEvent/" + eventId;
		}
		ra.addFlashAttribute("errorMsg", "Event Registration Failed!");

		return "redirect:/viewEvent/" + eventId;
	}

	@PostMapping("/withdrawEvent")
	public String withdrawEvent(@RequestParam("eventId") Integer eventId, Principal principal, RedirectAttributes ra) {

		Event event = eventService.getEventById(eventId);
		UserDetails user = userDetailsService.getUserDetailsByCollegeEmail(principal.getName());

		if (event != null && user != null) {
			eventRegistrationDetailsService.deleteByEventAndUser(event, user);
			ra.addFlashAttribute("successMsg", "Event Registration Withdrawal Successful");
			return "redirect:/viewEvent/" + eventId;
		}
		ra.addFlashAttribute("errorMsg", "Event Registration Withdrawal Failed!");
		return "redirect:/viewEvent/" + eventId;
	}

	@GetMapping("/registerEventAsGuest")
	public String openRegisterAsGuestPage(@RequestParam("eventId") Integer eventId, Model model) {
		Event event = eventService.getEventById(eventId);
		model.addAttribute("event", event);
		model.addAttribute("academicYears", academicYearService.getActiveAcademicYears());
		return "register-event-as-guest";
	}

	@PostMapping("/registerEventAsGuest")
	public String registerEventAsGuest(@ModelAttribute EventRegistrationDetails registration,
			@RequestParam("eventId") Integer eventId, RedirectAttributes redirectAttributes) {
		try {
			Event event = eventService.getEventById(eventId);
			registration.setEvent(event); // link event to registration
			registration.setRegisteredMember(false);
			registration.setRegistrationDate(LocalDateTime.now());
			registration.setAttendance(false);
			eventRegistrationDetailsService.save(registration);
			redirectAttributes.addFlashAttribute("successMsg", "Successfully registered for the event!");
		} catch (Exception e) {
			redirectAttributes.addFlashAttribute("errorMsg", "Registration failed");
		}
		return "redirect:/viewEvent/" + eventId;
	}

	@GetMapping("/contact")
	public String openContactPage(Model model) {
		// Add the API key to the model so the HTML can access it
		model.addAttribute("web3FormsApiKey", web3FormsApiKey);
		return "contact";
	}

	@GetMapping("/register")
	public String openRegisterPage(Model model) {
		List<AcademicYear> academicYear = academicYearService.getActiveAcademicYears();
		model.addAttribute("academicYear", academicYear);
		return "register";
	}

	@GetMapping("/signin")
	public String openLoginPage(HttpSession session, Model model) {
		Object errorMsg = session.getAttribute("errorMsg");
		if (errorMsg != null) {
			model.addAttribute("errorMsg", errorMsg.toString());
			session.removeAttribute("errorMsg");
		}
		return "login";
	}

	@PostMapping("/registerUser")
	public String registerUser(@ModelAttribute UserDetails userDetails, @RequestParam("image") MultipartFile file,
			HttpServletRequest request, RedirectAttributes ra) {

		String baseUrl = request.getRequestURL().toString().replace(request.getServletPath(), "");

		String message = userDetailsService.registerUser(userDetails, file, baseUrl);

		if (message.equals("success")) {
			ra.addFlashAttribute("successMsg",
					"User Registered Successfully, Check Your College Mail to verify Your Account.");
		} else {
			ra.addFlashAttribute("errorMsg", message);
		}

		return "redirect:/register";
	}

	@GetMapping("/verify-account")
	public String verifyAccount(@RequestParam("code") String code, Model model) {
		boolean verified = userDetailsService.verifyUser(code);
		if (verified) {
			model.addAttribute("successMsg",
					"Account verified successfully! You can now log in and explore the Brain Logic Club features.");
		} else {
			model.addAttribute("errorMsg",
					"The verification code is either invalid or expired or the account is already verified.");
		}
		return "account-verification";
	}

	@GetMapping("/forgot-password")
	public String openForgotPassword(@RequestParam(value = "code", required = false) String code, Model model) {
		model.addAttribute("isCodeValid", code != null && userDetailsService.verifyForgotPasswordCode(code));
		model.addAttribute("code", code);
		return "forgot-password";
	}

	@PostMapping("/forgot-password/send")
	public String processForgotRequest(@RequestParam("collegeEmail") String collegeEmail, RedirectAttributes ra,
			HttpServletRequest request) {
		try {
			userDetailsService.generateAndSendForgotPasswordCode(collegeEmail, request);
			ra.addFlashAttribute("successMsg", "A reset link has been sent to your college email.");
		} catch (RuntimeException e) {
			ra.addFlashAttribute("errorMsg", e.getMessage());
		}
		return "redirect:/forgot-password";
	}

	@PostMapping("/forgot-password/reset")
	public String resetPassword(@RequestParam("code") String code, @RequestParam("password") String password,
			@RequestParam("confirmPassword") String confirmPassword, RedirectAttributes ra) {
		if (!password.equals(confirmPassword)) {
			ra.addFlashAttribute("errorMsg", "Passwords do not match.");
			return "redirect:/forgot-password?code=" + code;
		}

		String result = userDetailsService.resetPassword(code, password);
		if (result.equals("success")) {
			ra.addFlashAttribute("successMsg", "Password changed successfully. You can now log in.");
			return "redirect:/signin";
		} else {
			ra.addFlashAttribute("errorMsg", result);
			return "redirect:/forgot-password";
		}
	}

}
