package iris.ascendcs.eshopkart.validationservice.model.external;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EKartUserDetails {
	String username;
	String email;
}
