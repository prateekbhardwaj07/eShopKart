package iris.ascendcs.eshopkart.orderservice.external.client;

import iris.ascendcs.eshopkart.orderservice.exception.CustomException;
import iris.ascendcs.eshopkart.orderservice.external.request.PaymentRequest;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@CircuitBreaker(name="external",fallbackMethod = "fallback")
@FeignClient(name="PAYMENT-SERVICE/payment")
public interface PaymentService {
    @PostMapping
    public ResponseEntity<Long> doPayment(@RequestBody PaymentRequest paymentRequest);
    
    default ResponseEntity<Long> fallback(Exception ex){
        throw new CustomException("Payment Service is down","UNAVAILABLE",500);
    }
}
