package iris.ascendcs.eshopkart.userservice.model.users;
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

	private Long userId;
	private String username;
	private String password;
	private List<String> userAuthorities;
	

	public EKartUserDetails(Long userId, String username, String password, List<String> userAuthorities) {
		super();
		this.userId = userId;
		this.username = username;
		this.password = password;
		this.userAuthorities = userAuthorities;
	}

	public static class EKartUserDetailsBuilder {
		private Long userId;
		private String username;
		private String password;
		private List<String> authorities;
		
		public EKartUserDetailsBuilder userId(Long loggedInUserId) {
			this.userId = loggedInUserId;
			return this;
		}
		
		public EKartUserDetailsBuilder username(String username) {
			this.username = username;
			return this;
		}
		
		public EKartUserDetailsBuilder password(String password) {
			this.password = password;
			return this;
		}
		
		public EKartUserDetailsBuilder authorities(List<String> authorityList) {
			this.authorities = authorityList;
			return this;
		}
		
		public EKartUserDetails build() {
			return new EKartUserDetails(userId, username, password, authorities);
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
				.map(role -> new SimpleGrantedAuthority("ROLE_" + role))
				.collect(Collectors.toList());
		return authorities;
	}
	
	public Long getUserId() {
		return userId;
	}

	@Override
	public String getPassword() {
		return password;
	}

	@Override
	public String getUsername() {
		return username;
	}
	
	public String getUserAuthorities(){
		return (userAuthorities != null ? userAuthorities.stream().collect(Collectors.joining("#")): "");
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

	@Override
	public String toString() {
		return String.join("$$", getUsername(), getPassword(), getUserAuthorities(),
				String.valueOf(isAccountNonExpired()), String.valueOf(isAccountNonLocked()), 
				String.valueOf(isCredentialsNonExpired()), String.valueOf(isEnabled()));
	}
	
	
		
}
