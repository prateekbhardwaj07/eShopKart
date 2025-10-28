package iris.ascendcs.eshopkart.userservice.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import iris.ascendcs.eshopkart.userservice.model.dao.ProfileDetail;
import iris.ascendcs.eshopkart.userservice.repository.ProfileDetailRepository;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class ProfileService {

	@Autowired
	private ProfileDetailRepository repository;
	
	public String saveAndUpdateProfile(ProfileDetail detail) {
		String status = "";
		try {
			if(repository.save(detail) != null) {
				status = "success";
			}
		}
		catch(Exception ex) {
			log.error("Exception occured while storing profileData : {}", ex.getMessage());
		}
		return status;
	}
	
	public List<ProfileDetail> getProfilesForUser(Long userId){
		List<ProfileDetail> details = null;
		try {
			details = repository.findByUserId(userId);
		}
		catch(Exception ex) {
			log.error("Exception occured while fetching profileData : {}", ex.getMessage());
		}
		return details;
	}
}
