package iris.ascendcs.eshopkart.userservice.service.auth;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import iris.ascendcs.eshopkart.userservice.model.dao.UserCredential;
import iris.ascendcs.eshopkart.userservice.model.users.EKartUserDetails;
import iris.ascendcs.eshopkart.userservice.repository.UserCredentialRepository;

@Service
public class EKartUserDetailsService implements UserDetailsService {
	 	@Autowired
	    UserCredentialRepository userRepository;

	    @Override
	    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
	       UserCredential credential = userRepository.findByUsername(username)
	        		.orElseThrow(() -> new UsernameNotFoundException("User Not Found for the username: " + username));	       
			return EKartUserDetails.EKartUserDetailsBuilder.builder()
					.with($ -> $
							.userId(credential.getId())
							.username(credential.getUsername())
							.password(credential.getPassword())
							.authorities(credential.getRoles()))
					.build();
	    }
	    
}
