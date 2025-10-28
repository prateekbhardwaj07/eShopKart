package iris.ascendcs.eshopkart.paymentservice.external.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public class EKartUserDetails implements UserDetails {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private String username;
	private String password;
	private List<String> userAuthorities;

	public EKartUserDetails(String username, String password) {
		super();
		this.username = username;
		this.password = password;
		this.userAuthorities = new ArrayList<>();
	}
	
	public static class EKartUserDetailsBuilder {
		private String username;
		private String password;
		
		public EKartUserDetailsBuilder username(String username) {
			this.username = username;
			return this;
		}
		
		public EKartUserDetailsBuilder password(String password) {
			this.password = password;
			return this;
		}
		
		public EKartUserDetails build() {
			return new EKartUserDetails(username, password);
		}
		
		public static EKartUserDetailsBuilder builder() {
			return new EKartUserDetailsBuilder();
		}
		
		public EKartUserDetailsBuilder with(Consumer<EKartUserDetailsBuilder> builderFunction) {
			builderFunction.accept(this);
			return this;
		}
	}
	
	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		List<GrantedAuthority> authorities = userAuthorities.stream()
				.map(role -> new SimpleGrantedAuthority(role))
				.collect(Collectors.toList());
		return authorities;
	}

	@Override
	public String getPassword() {
		return password;
	}

	@Override
	public String getUsername() {
		return username;
	}

	@Override
	public boolean isAccountNonExpired() {
		return false;
	}

	@Override
	public boolean isAccountNonLocked() {
		return true;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return true;
	}

	@Override
	public boolean isEnabled() {
		return true;
	}
	
	
}
