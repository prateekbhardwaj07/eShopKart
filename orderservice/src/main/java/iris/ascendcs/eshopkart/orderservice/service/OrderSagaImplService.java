package iris.ascendcs.eshopkart.orderservice.service;

import java.time.Instant;
import java.util.Random;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.stereotype.Service;

import iris.ascendcs.eshopkart.orderservice.model.OrderSentRequest;
import iris.ascendcs.eshopkart.orderservice.sagas.command.CreateOrderCommand;
import jakarta.inject.Inject;

@Service
public class OrderSagaImplService {

	@Inject
	private transient CommandGateway commandGateway;
    
    public String createOrder(OrderSentRequest orderSentModel) {
    	long orderId = new Random().nextLong();

        CreateOrderCommand createOrderCommand
                = CreateOrderCommand.builder()
                .orderId(orderId)
                .productId(orderSentModel.getProductId())
                .orderDate(Instant.now())
                .orderStatus("CREATED")
                .amount(orderSentModel.getOrderAmount())
                .build();
                

        commandGateway.sendAndWait(createOrderCommand);

        return "Order Created";
    }
    
}
