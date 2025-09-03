package in.ac.trident.blc.main.config;

import java.io.IOException;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class AuthFailureHandlerImpl implements AuthenticationFailureHandler {

	@Override
	public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
			AuthenticationException exception) throws IOException, ServletException {
		String errorMessage;

		if (exception instanceof UsernameNotFoundException) {
			errorMessage = "No account exists for this email. Try another or register.";
		} else if (exception instanceof BadCredentialsException) {
			errorMessage = "Incorrect Password";
		} else if ("DISABLED_ACCOUNT".equals(exception.getMessage())) {
			errorMessage = "Your Account Is Disabled, Contact Admin";
		} else if ("UNVERIFIED_ACCOUNT".equals(exception.getMessage())) {
			errorMessage = "Please verify your email first. Check your college inbox.";
		} else if ("INACTIVE_ACCOUNT".equals(exception.getMessage())) {
			errorMessage = "Account is inactive. Contact Admin.";
		} else {
			errorMessage = "Login failed, Contact Admin";
		}

		request.getSession().setAttribute("errorMsg", errorMessage);
		response.sendRedirect("/signin?error");
	}

}
