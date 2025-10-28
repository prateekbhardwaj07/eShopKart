package iris.ascendcs.eshopkart.cloudgateway.external.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import iris.ascendcs.ekartshop.commonservice.model.exceptions.CustomException;


@CircuitBreaker(name="external",fallbackMethod = "fallback")
@FeignClient(name="USER-SERVICE/authentication")
public interface UsersService {
	
	@GetMapping("/get-details")
	public ResponseEntity<UserDetails> getUserDetails(@RequestParam String username);
	
	default ResponseEntity<Long> fallback(Exception ex){
        throw new CustomException("Payment Service is down","UNAVAILABLE",500);
    }

}
