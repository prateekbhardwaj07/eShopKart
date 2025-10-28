package iris.ascendcs.eshopkart.paymentservice.external.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import iris.ascendcs.ekartshop.commonservice.model.enums.PaymentMode;
import iris.ascendcs.eshopkart.paymentservice.external.exception.CustomException;
import iris.ascendcs.eshopkart.paymentservice.external.request.PaymentValidationRequest;



@CircuitBreaker(name="external",fallbackMethod = "fallback")
@FeignClient(name="VALIDATION-SERVICE/validate")
public interface ValidationService {
	
	@GetMapping("getPGChannels")
	List<String> getAvailableGateways();
	
	@GetMapping("/getPaymentMode/{gateway}")
	List<PaymentMode> getAvailableModes(@PathVariable String gateway);

	@PostMapping("/checkPayment")
	String checkPaymentDetails(@RequestBody PaymentValidationRequest validationRequest);
	
	default ResponseEntity<Void> fallback(Exception ex){
        throw new CustomException("Product Service is down","UNAVAILABLE",500);
    }
}
