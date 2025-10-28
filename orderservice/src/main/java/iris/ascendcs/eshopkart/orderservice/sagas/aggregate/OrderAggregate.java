package iris.ascendcs.eshopkart.orderservice.sagas.aggregate;

import java.time.Instant;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;
import org.springframework.beans.BeanUtils;

import iris.ascendcs.ekartshop.commonservice.sagas.command.CancelOrderCommand;
import iris.ascendcs.ekartshop.commonservice.sagas.command.CompleteOrderCommand;
import iris.ascendcs.ekartshop.commonservice.sagas.event.CancelOrderEvent;
import iris.ascendcs.ekartshop.commonservice.sagas.event.CompletedOrderEvent;
import iris.ascendcs.eshopkart.orderservice.sagas.command.CreateOrderCommand;
import iris.ascendcs.eshopkart.orderservice.sagas.event.OrderCreatedEvent;

@Aggregate
public class OrderAggregate {

	@AggregateIdentifier
	private long orderId;
    private long productId;
    private long paymentId;
    private long quantity;
    private Instant orderDate;
    private String orderStatus;
    private String paymentStatus;
    private double amount;
    
    public OrderAggregate() {}
    
    @CommandHandler
    public OrderAggregate(CreateOrderCommand createOrderCommand) {
    	OrderCreatedEvent orderCreatedEvent = new OrderCreatedEvent();
    	BeanUtils.copyProperties(createOrderCommand, orderCreatedEvent);
    	AggregateLifecycle.apply(orderCreatedEvent);
    }
    
    @EventSourcingHandler
    public void on(OrderCreatedEvent event) {
    	this.orderId = event.getOrderId();
    	this.productId = event.getProductId();
    	this.quantity = event.getQuantity();
    	this.orderDate = event.getOrderDate();
    	this.orderStatus = event.getOrderStatus();
    	this.amount = event.getAmount();
    }
    
    @CommandHandler
    public void handle(CompleteOrderCommand completeOrderCommand) {
    	CompletedOrderEvent completedOrderEvent = new CompletedOrderEvent();
    	BeanUtils.copyProperties(completeOrderCommand, completedOrderEvent);
    	AggregateLifecycle.apply(completedOrderEvent);
    }
    
    @EventSourcingHandler
    public void on(CompletedOrderEvent event) {
    	this.orderId = event.getOrderId();
    	this.paymentId = event.getPaymentId();
    	this.amount = event.getAmount();
    	this.paymentStatus = event.getPaymentStatus();
    }
    
    @CommandHandler
    public void handle(CancelOrderCommand cancelOrderCommand) {
    	CancelOrderEvent cancelOrderEvent = new CancelOrderEvent();
    	BeanUtils.copyProperties(cancelOrderCommand, cancelOrderEvent);
    	AggregateLifecycle.apply(cancelOrderEvent);
    }
    
    @EventSourcingHandler
    public void on(CancelOrderEvent event) {
    	this.orderStatus = event.getOrderStatus();
    }
}
