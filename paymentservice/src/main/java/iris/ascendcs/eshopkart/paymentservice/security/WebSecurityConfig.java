package iris.ascendcs.eshopkart.paymentservice.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import iris.ascendcs.eshopkart.paymentservice.filters.JwtTokenRequestFilter;


@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class WebSecurityConfig {
	
	private final JwtTokenRequestFilter jwtTokenRequestFilter;
	WebSecurityConfig(JwtTokenRequestFilter jwtTokenRequestFilter) {
		this.jwtTokenRequestFilter = jwtTokenRequestFilter;
	}
	
	
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

		http.authorizeHttpRequests(authorizeRequests -> authorizeRequests.anyRequest().authenticated())
			.addFilterBefore(jwtTokenRequestFilter, UsernamePasswordAuthenticationFilter.class)
			.sessionManagement(management -> management.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
		return http.build();
    }
}
