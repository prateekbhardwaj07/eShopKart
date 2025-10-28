package iris.ascendcs.eshopkart.userservice.model.response;

import java.util.List;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserDetailsResponse {

	private Long userId;
	private String username;
	private String password;
	private List<String> userRoles;
	private Boolean accountEnabled;
	
}
