package iris.ascendcs.eshopkart.paymentservice.external.service;

import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import iris.ascendcs.eshopkart.paymentservice.external.model.EKartUserDetails;

@Service
public class JwtService {
	
	private static final Logger logger = LoggerFactory.getLogger(JwtService.class);
	
	@Value("${secret-key}")
	private String secretKey;
	
	@Value("${expire-time}")
	private long expireTimeMs;
	
	@Value("${authority-key}")
	private String authorityKey;
	
	public String getUsernameFromToken(String token) {
        return getClaimFromToken(token, Claims::getSubject);
    }

    public Date getExpirationDateFromToken(String token) {
        return getClaimFromToken(token, Claims::getExpiration);
    }

    public <T> T getClaimFromToken(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = getAllClaimsFromToken(token);
        return claimsResolver.apply(claims);
    }

    private Claims getAllClaimsFromToken(String token) {
        return Jwts.parser()
                .setSigningKey(secretKey)
                .parseClaimsJws(token)
                .getBody();
    }

    private Boolean isTokenExpired(String token) {
        final Date expiration = getExpirationDateFromToken(token);
        return expiration.before(new Date());
    }

    private Map<String, Object> getTokenHeaders() {
		Map<String, Object> headers = new HashMap<>();
		headers.put("typ", "JWT");
		headers.put("alg", "HS256");
		return headers;
	}
    
    public String generateToken(Authentication authentication) {
    	String authorities = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.joining(","));
        

        return Jwts.builder()
        		.setHeader(getTokenHeaders())
                .setSubject(authentication.getName())
                .claim(authorityKey, authorities)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + expireTimeMs*1000))
                .signWith(SignatureAlgorithm.HS256, secretKey)
                .compact();
    }

    public boolean validateToken(final String token) {
		return !isTokenExpired(token) && getUsernameFromToken(token) != null;
	}
    

    public UsernamePasswordAuthenticationToken getAuthenticationToken(final String token, final String username) {

    	if(getUsernameFromToken(token) == null || !username.equals(getUsernameFromToken(token))) {
    		logger.error("Username from token is null or does not match the provided username");
    		return null;
    	}
    	
		UserDetails userDetails = EKartUserDetails.EKartUserDetailsBuilder.builder().username(username).password("")
				.build();
        final Claims claims = Jwts.parser().setSigningKey(secretKey).parseClaimsJws(token).getBody();
        final Collection<? extends GrantedAuthority> authorities =
                Arrays.stream(claims.get(authorityKey).toString().split(","))
                        .map(SimpleGrantedAuthority::new)
                        .collect(Collectors.toList());

        return new UsernamePasswordAuthenticationToken(userDetails, token, authorities);
    }
}