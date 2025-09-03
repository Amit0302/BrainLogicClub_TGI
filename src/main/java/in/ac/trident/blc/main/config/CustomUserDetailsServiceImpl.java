package in.ac.trident.blc.main.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import in.ac.trident.blc.main.repository.UserDetailsRepository;

@Service
public class CustomUserDetailsServiceImpl implements UserDetailsService {
	@Autowired
	private UserDetailsRepository userDetailsRepository;

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		in.ac.trident.blc.main.model.UserDetails user = userDetailsRepository.findByCollegeEmail(username);

		if (user == null) {
			throw new UsernameNotFoundException("User Not Found");
		}

		if ("Unverified".equalsIgnoreCase(user.getAccountStatus())) {
			throw new RuntimeException("UNVERIFIED_ACCOUNT");
		}

		if (!user.getIsActive()) {
			throw new RuntimeException("INACTIVE_ACCOUNT");
		}

		if (!user.getIsEnable()) {
			throw new DisabledException("DISABLED_ACCOUNT");
		}

		return new CustomUser(user);
	}

}
