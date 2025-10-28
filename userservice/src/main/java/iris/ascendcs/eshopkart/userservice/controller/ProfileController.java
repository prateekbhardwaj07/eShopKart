package iris.ascendcs.eshopkart.userservice.controller;

import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import iris.ascendcs.eshopkart.userservice.model.dao.ProfileDetail;
import iris.ascendcs.eshopkart.userservice.service.ProfileService;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/profile")
public class ProfileController {

	@Autowired
	private ProfileService profileService;
	
	@PostMapping("/create-profile")
	public ResponseEntity<String> createProfile(@RequestBody ProfileDetail detail){
		String status = profileService.saveAndUpdateProfile(detail);
		if(status.equalsIgnoreCase("success"))
			return ResponseEntity.ok(status);
		return ResponseEntity.badRequest().body("Incorrect Data");
	}
	
	@GetMapping("/get-profile")
	public ResponseEntity<List<ProfileDetail>> getProfilesData(@RequestParam("userId") Long userId){
		List<ProfileDetail> data = profileService.getProfilesForUser(userId);
		if(Objects.nonNull(data) && data.size() > 0)
			return ResponseEntity.ok(data);
		return ResponseEntity.badRequest().body(null);
	}
}
