package iris.ascendcs.eshopkart.orderservice.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import brave.sampler.Sampler;
import iris.ascendcs.eshopkart.orderservice.model.OrderRequest;
import iris.ascendcs.eshopkart.orderservice.model.OrderResponse;
import iris.ascendcs.eshopkart.orderservice.model.OrderSentRequest;
import iris.ascendcs.eshopkart.orderservice.service.OrderSagaImplService;
import iris.ascendcs.eshopkart.orderservice.service.OrderService;
import lombok.extern.log4j.Log4j2;

@RestController
@RequestMapping("/order")
@Log4j2
public class OrderController {

    @Autowired
    private OrderService orderService;
    
    @Autowired
    private OrderSagaImplService orderSagaService;

    @Bean
    public Sampler defaultSampler() {
        return Sampler.ALWAYS_SAMPLE;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/placeOrder")
    public ResponseEntity<Long> placeOrder(@RequestBody OrderRequest orderRequest) {

        long orderId = orderService.placeOrder(orderRequest);
        log.info("Order Id: {}", orderId);
        return new ResponseEntity<>(orderId, HttpStatus.OK);
    }

    @PreAuthorize("hasRole('ADMIN') || hasRole('EDITOR')")
    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getOrderDetails(@PathVariable long orderId) {
        OrderResponse orderResponse
                = orderService.getOrderDetails(orderId);

        return new ResponseEntity<>(orderResponse,
                HttpStatus.OK);
    }
    
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/createOrder")
    public ResponseEntity<String> createOrder(@RequestBody OrderSentRequest orderSentRequest){
    	String response = 
    			orderSagaService.createOrder(orderSentRequest);
    	if(response.equalsIgnoreCase("order created"))	return ResponseEntity.ok(response);
    	return ResponseEntity.badRequest().body("order creation failed");
    }
    


}
