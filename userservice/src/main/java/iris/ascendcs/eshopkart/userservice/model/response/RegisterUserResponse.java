package iris.ascendcs.eshopkart.userservice.model.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RegisterUserResponse {
	String status;
	Integer userId;
	
}
