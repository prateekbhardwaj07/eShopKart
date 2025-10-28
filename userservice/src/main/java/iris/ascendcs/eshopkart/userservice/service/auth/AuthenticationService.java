package iris.ascendcs.eshopkart.userservice.service.auth;


import java.util.Collection;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import iris.ascendcs.eshopkart.userservice.model.dao.UserCredential;
import iris.ascendcs.eshopkart.userservice.model.response.LoginResponse;
import iris.ascendcs.eshopkart.userservice.model.response.RegisterUserResponse;
import iris.ascendcs.eshopkart.userservice.model.response.UserDetailsResponse;
import iris.ascendcs.eshopkart.userservice.model.users.EKartUserDetails;
import iris.ascendcs.eshopkart.userservice.repository.UserCredentialRepository;
import iris.ascendcs.eshopkart.userservice.service.CacheService;

@Service
public class AuthenticationService {
	
	private static final Logger logger = LoggerFactory.getLogger(AuthenticationService.class); 

	@Autowired
	private UserCredentialRepository repository;
	
	@Autowired
	private PasswordEncoder passwordEncoder;
	
	@Autowired
	private JwtService jwtService;
	
	@Autowired
	private AuthenticationManager authenticationManager;
	
	@Autowired
	private CacheService cacheService;
	
	@Autowired
	private EKartUserDetailsService userDetailsService;
	
	public RegisterUserResponse saveUser(UserCredential userCredential) {
		UserCredential savedCredential = null;
		try {
			userCredential.setPassword(passwordEncoder.encode(userCredential.getPassword()));
			savedCredential = repository.save(userCredential);
			return RegisterUserResponse.builder()
					.status("success").userId(savedCredential.getId().intValue()).build();
		}
		catch(Exception ex) {
			logger.error("Exception while storing user credentials : {}", ex.getMessage());
		}
		return null;
	}
	
	public LoginResponse loginUser(String username, String password) {
		try {
			Authentication authentication = authenticationManager
					.authenticate(new UsernamePasswordAuthenticationToken(username, password));
			if(authentication.isAuthenticated()) {
				String token = generateToken(authentication);
				EKartUserDetails userDetails = (EKartUserDetails) getEkartUserDetails(username);
				cacheService.saveUserInCache(token, userDetails.toString(), jwtService.getExpirationDateFromToken(token).getTime());
				
				return LoginResponse.builder().username(userDetails.getUsername())
						.roles(getRolesForAuthorities(userDetails.getAuthorities())).jwt(token).build();
			}
		}
		catch(Exception ex) {
			logger.error("Exception while fetching user credentials : {}", ex);
		}
		return null;
	}
	
	public UserDetailsResponse getEkartUserDetailsResponse(String username) {
		UserDetailsResponse detailsResponse = null;
		try {
			EKartUserDetails details = (EKartUserDetails) userDetailsService.loadUserByUsername(username);
			detailsResponse = UserDetailsResponse.builder()
					.userId(details.getUserId())
					.username(details.getUsername())
					.password(details.getPassword())
					.userRoles(getRolesForAuthorities(details.getAuthorities()))
					.accountEnabled(details.isEnabled() && details.isAccountNonLocked())
					.build();
		}
		catch(Exception ex) {
			logger.error("UserDetails Not Present For ",username);
		}
		return detailsResponse;
	}
	
	public UserDetails getEkartUserDetails(String username) {
		EKartUserDetails details = null;
		try {
			details = (EKartUserDetails) userDetailsService.loadUserByUsername(username);
		}
		catch(Exception ex) {
			logger.error("UserDetails Not Present For ",username);
		}
		return details;
	}
	
	public boolean validateToken(String token) {
		return jwtService.validateToken(token);
	}
	

	private String generateToken(Authentication authentication) {
		return jwtService.generateToken(authentication);
	}
	
	private List<String> getRolesForAuthorities(Collection<? extends GrantedAuthority> authorities){
		return authorities.stream().map(GrantedAuthority::getAuthority).toList();
	}
	
}
