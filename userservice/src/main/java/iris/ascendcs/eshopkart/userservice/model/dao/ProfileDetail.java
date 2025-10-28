package iris.ascendcs.eshopkart.userservice.model.dao;

import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name="user_profile")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProfileDetail {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private Long userId;
	private String firstName;
	private String lastName;
	private String gender;
	private String profilePhoto;
	private List<String> addresses;
	private List<String> preferences;
}
