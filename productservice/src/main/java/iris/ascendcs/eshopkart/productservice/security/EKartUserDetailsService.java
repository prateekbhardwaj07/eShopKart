package iris.ascendcs.eshopkart.productservice.security;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class EKartUserDetailsService implements UserDetailsService {

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		UserDetails userDetails = null;
		try {
			Authentication contextAuthentication = SecurityContextHolder.getContext().getAuthentication();
			if(contextAuthentication != null && contextAuthentication.isAuthenticated()) {
				
				List<String> authorities = contextAuthentication.getAuthorities()
						.stream().map(authority -> authority.getAuthority())
						.toList();
				userDetails = new EKartUserDetails(contextAuthentication.getName(), "", authorities);
			}
		}
		catch(Exception ex) {
			log.error("Exception while setting userdetails object from authentication token", ex);
		}
		return userDetails;
	}

	
}
