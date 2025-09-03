package in.ac.trident.blc.main.controller;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import in.ac.trident.blc.main.model.UserDetails;
import in.ac.trident.blc.main.service.UserDetailsService;

@ControllerAdvice
public class GlobalModelAttribute {

	@Autowired
	private UserDetailsService userDetailsService;

	@ModelAttribute
	public void addCommonUser(Model model, Principal principal) {
		if (principal != null) {
			String email = principal.getName();
			UserDetails user = userDetailsService.getUserDetailsByCollegeEmail(email);
			model.addAttribute("user", user);
		}
	}

}
