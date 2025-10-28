package iris.ascendcs.eshopkart.cloudgateway.external.model;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserCredential {
	
	private Long id;
	private String username;
	private String email;
	private String password;
	private List<String> roles;
	

}
