package iris.ascendcs.eshopkart.orderservice.external.interceptor;

import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import feign.RequestInterceptor;
import feign.RequestTemplate;

@Configuration
public class JwtTokenInterceptor implements RequestInterceptor {
	@Override
	public void apply(RequestTemplate template) {
		// Retrieve the JWT token from the SecurityContextHolder
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if(authentication != null && authentication.getCredentials() instanceof Object) {
			String jwtToken = (String) authentication.getCredentials();
			// Add the JWT token to the Authorization header
			template.header("Authorization", "Bearer " + jwtToken);
		}
			
	}
}
