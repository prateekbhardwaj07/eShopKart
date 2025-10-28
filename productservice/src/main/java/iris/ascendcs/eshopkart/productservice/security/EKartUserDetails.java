package iris.ascendcs.eshopkart.productservice.security;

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
		this.userAuthorities = new ArrayList<String>();
	}
	
	public EKartUserDetails(String username, String password, List<String> authorities) {
		super();
		this.username = username;
		this.password = password;
		this.userAuthorities = authorities;
	}
	
	public static class EKartUserDetailsBuilder {
		private String username;
		private String password;
		private List<String> authorities;
		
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
			return new EKartUserDetails(username, password, authorities);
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
	
	private String getAuthoritiesToken() {
		if(this.userAuthorities.isEmpty()) {
			return null;
		}
		return this.userAuthorities.stream().collect(Collectors.joining("#"));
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
	
	@Override
	public String toString() {
		return this.username + "$$" + this.password + "$$" + getAuthoritiesToken() + "$$";
	}
	
	
}
