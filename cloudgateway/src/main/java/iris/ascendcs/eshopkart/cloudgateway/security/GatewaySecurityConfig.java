package iris.ascendcs.eshopkart.cloudgateway.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.userdetails.MapReactiveUserDetailsService;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration
@EnableWebFluxSecurity
public class GatewaySecurityConfig {

	@Bean
	SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) throws Exception {
		return http
				.authorizeExchange(exchanges -> exchanges.anyExchange().permitAll())
				.csrf(ServerHttpSecurity.CsrfSpec::disable)
				.cors(corsCustomizer -> corsCustomizer.disable())
				.httpBasic(Customizer.withDefaults())
				.formLogin(ServerHttpSecurity.FormLoginSpec::disable)
				.build();
	}
	
	@Bean
	ReactiveUserDetailsService userDetailsService() {
		UserDetails user = User.withUsername("gatewayUser")
				.password("{noop}gatewaypwd")
				.roles("USER")
				.build();
		return new MapReactiveUserDetailsService(user);
	}
}
