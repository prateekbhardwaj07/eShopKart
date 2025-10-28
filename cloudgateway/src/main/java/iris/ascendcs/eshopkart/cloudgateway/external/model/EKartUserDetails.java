package iris.ascendcs.eshopkart.cloudgateway.external.model;

import java.util.Arrays;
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
	private List<SimpleGrantedAuthority> authorities;
	private boolean enabled;
	private boolean accountNonLocked;
	private boolean accountNonExpired;
	private boolean credentialsNonExpired;
	
	
	
	public EKartUserDetails() {
	}

	public EKartUserDetails(String username, String password, List<String> authorities) {
		super();
		this.username = username;
		this.password = password;
		this.authorities = getGrantedAuthorities(authorities);
		this.enabled = true;
		this.accountNonExpired = false;
		this.accountNonLocked = false;
		this.credentialsNonExpired = false;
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
		
		public EKartUserDetailsBuilder authorities(List<String> authorities) {
			this.authorities = authorities;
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
	
	public EKartUserDetails getUserDetailsObject(String delimText) {
		String[] tokens = delimText.split("[$]2");
		if(tokens.length == 7) {
			this.username = tokens[0];
			this.password = tokens[1];
			this.authorities = Arrays.stream(tokens[2].split("#")).map(tokenRole -> new SimpleGrantedAuthority(tokenRole)).toList();
			this.accountNonExpired = Boolean.valueOf(tokens[3]);
			this.accountNonLocked = Boolean.valueOf(tokens[4]);
			this.credentialsNonExpired = Boolean.valueOf(tokens[5]);
			this.enabled = Boolean.valueOf(tokens[6]);
		}
		return this;
	}
	
	private List<SimpleGrantedAuthority> getGrantedAuthorities(List<String> userAuthorities) {
		return userAuthorities.stream().map(authority -> new SimpleGrantedAuthority(authority.substring(4))).toList();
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
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return authorities;
	}

	@Override
	public boolean isAccountNonExpired() {
		return accountNonExpired;
	}

	@Override
	public boolean isAccountNonLocked() {
		return accountNonLocked;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return credentialsNonExpired;
	}

	@Override
	public boolean isEnabled() {
		return enabled;
	}
	
}
