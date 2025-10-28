package iris.ascendcs.eshopkart.paymentservice.filters;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import iris.ascendcs.eshopkart.paymentservice.external.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class JwtTokenRequestFilter extends OncePerRequestFilter {

	@Autowired
	JwtService jwtService;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws IOException, ServletException {
		String loggedInUser = (String) request.getAttribute("loggedInUser");
		String jwtToken = request.getHeader("requestToken");

		if (loggedInUser != null && jwtToken != null && jwtService.validateToken(jwtToken)) {
			UsernamePasswordAuthenticationToken authentication = jwtService.getAuthenticationToken(jwtToken,
					loggedInUser);
			
			if(authentication == null) {
				throw new ServletException("Token Authentication Failed in Request");
			}
			
			authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
			SecurityContextHolder.getContext().setAuthentication(authentication);
			filterChain.doFilter(request, response);
			
		} else {
			throw new ServletException("Invalid Token in Request");
		}
	}
}
