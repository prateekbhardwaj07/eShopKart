package iris.ascendcs.eshopkart.orderservice.sagas.event;

import java.util.Optional;

import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

import iris.ascendcs.ekartshop.commonservice.sagas.event.CancelOrderEvent;
import iris.ascendcs.ekartshop.commonservice.sagas.event.CompletedOrderEvent;
import iris.ascendcs.eshopkart.orderservice.entity.Order;
import iris.ascendcs.eshopkart.orderservice.repository.OrderRepository;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class OrderEventsHandler {

	private OrderRepository orderRepository;
	
	public OrderEventsHandler(OrderRepository orderRepository) {
		this.orderRepository = orderRepository;
	}
	
	@EventHandler
	public void on(OrderCreatedEvent event) {
		Optional<Order> orderOptional = orderRepository.findById(event.getOrderId());
		if(!orderOptional.isPresent()) {
			Order order = new Order();
			
			order.setOrderDate(event.getOrderDate());
			order.setOrderStatus(event.getOrderStatus());
			order.setAmount(Double.valueOf(event.getAmount()).longValue());
			order.setProductId(event.getProductId());
			order.setQuantity(event.getQuantity());
			
			Order savedOrder;
			if((savedOrder = orderRepository.save(order)) != null) {
				log.info("Order Saved Successfully with order Id : {}", savedOrder.getOrderId());
				event.setOrderId(savedOrder.getOrderId());
			}
			else {
				event.setOrderId(-1l);
			}
		}
	}
	
	@EventHandler
	public void on(CompletedOrderEvent event) {
		Optional<Order> orderOptional = orderRepository.findById(event.getOrderId());
		if(orderOptional.isPresent()) {
			Order order = orderOptional.get();
			order.setOrderStatus("COMPLETED");
			
			Order savedOrder;
			if((savedOrder = orderRepository.save(order)) != null) {
				log.info("Order Updated Successfully with order Id : {}", savedOrder.getOrderId());
				event.setOrderId(savedOrder.getOrderId());
			}
		}
	}
	
	@EventHandler
	public void on(CancelOrderEvent event) {
		Optional<Order> orderOptional = orderRepository.findById(event.getOrderId());
		if(orderOptional.isPresent()) {
			Order order = orderOptional.get();
			order.setOrderStatus(event.getOrderStatus());
			
			Order savedOrder;
			if((savedOrder = orderRepository.save(order)) != null) {
				log.info("Order Cancelled Successfully with order Id : {}", savedOrder.getOrderId());
				event.setOrderId(savedOrder.getOrderId());
			}
		}
	}
}
