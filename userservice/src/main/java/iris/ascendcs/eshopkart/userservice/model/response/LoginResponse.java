package iris.ascendcs.eshopkart.userservice.model.response;

import java.util.List;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginResponse {
	String jwt;
	String username;
	List<String> roles;
}
