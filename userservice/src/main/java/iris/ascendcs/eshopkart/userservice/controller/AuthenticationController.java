package iris.ascendcs.eshopkart.userservice.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import iris.ascendcs.eshopkart.userservice.model.dao.UserCredential;
import iris.ascendcs.eshopkart.userservice.model.request.AuthRequest;
import iris.ascendcs.eshopkart.userservice.model.response.LoginResponse;
import iris.ascendcs.eshopkart.userservice.model.response.RegisterUserResponse;
import iris.ascendcs.eshopkart.userservice.model.response.UserDetailsResponse;
import iris.ascendcs.eshopkart.userservice.service.auth.AuthenticationService;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/authentication")
public class AuthenticationController {

	private final AuthenticationService authService;

    AuthenticationController(AuthenticationService authService) {
        this.authService = authService;
    }
	
	@PostMapping("/register")
	public ResponseEntity<RegisterUserResponse> addNewUser(@RequestBody UserCredential user) {
		log.debug("Inside Register User API");
		RegisterUserResponse registerResponse = authService.saveUser(user);
		if(registerResponse != null) {
			return ResponseEntity.ok(registerResponse);
		}
		return ResponseEntity.badRequest().body(
				RegisterUserResponse.builder().status("failed").userId(-1).build());
	}
	
	@PostMapping("/login")
	public ResponseEntity<LoginResponse> getToken(@RequestBody AuthRequest authRequest) {
	
		LoginResponse loginResponse = authService.loginUser(authRequest.getUsername(), authRequest.getPassword());
		if(loginResponse != null) {
			return ResponseEntity.ok(loginResponse);
		}
		return ResponseEntity.badRequest().body(LoginResponse.builder().build());
	}

	@GetMapping("/get-details")
	public ResponseEntity<UserDetailsResponse> getUserDetails(@RequestParam String username){
		UserDetailsResponse detailsResponse = authService.getEkartUserDetailsResponse(username);
		if(detailsResponse != null) {
			return ResponseEntity.ok(detailsResponse);
		}
		return ResponseEntity.badRequest().body(null);
	}
}
