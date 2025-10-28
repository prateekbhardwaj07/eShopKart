package iris.ascendcs.eshopkart.productservice.sagas.aggregate;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;
import org.springframework.beans.BeanUtils;

import iris.ascendcs.ekartshop.commonservice.sagas.command.BlockProductCommand;
import iris.ascendcs.ekartshop.commonservice.sagas.command.UnblockProductCommand;
import iris.ascendcs.ekartshop.commonservice.sagas.event.ProductBlockedEvent;
import iris.ascendcs.ekartshop.commonservice.sagas.event.UnblockProductEvent;
import lombok.extern.slf4j.Slf4j;

@Aggregate
@Slf4j
public class ProductAggregate {

	@AggregateIdentifier
	long productId;
	long orderId;
	long quantity;
	double totalPrice;
	
	public ProductAggregate() {}
	
	@CommandHandler
	public ProductAggregate(BlockProductCommand blockCommand) {
		//validate the blockCommand and send event with blocked TRUE
		log.info("Executing BlockProductCommand for " +
                "Order Id: {} and Product Id: {}",
                blockCommand.getOrderId(),
                blockCommand.getProductId());
		
		ProductBlockedEvent blockedEvent = 
				new ProductBlockedEvent(blockCommand.getProductId(), blockCommand.getOrderId(), 
						blockCommand.getQuantity(), blockCommand.getTotalPrice(), true, blockCommand.getPaymentDetail());
		
		AggregateLifecycle.apply(blockedEvent);
	}
	
	@EventSourcingHandler
	public void on(ProductBlockedEvent event) {
		this.productId = event.getProductId();
		this.orderId = event.getOrderId();
		this.quantity = event.getQuantity();
		this.totalPrice = event.getOrderAmount();
	}
	
	@CommandHandler
	public ProductAggregate(UnblockProductCommand unblockCommand) {
		UnblockProductEvent unblockEvent = new UnblockProductEvent();
		BeanUtils.copyProperties(unblockCommand, unblockEvent);
		
		AggregateLifecycle.apply(unblockEvent);
	}
	
	@EventSourcingHandler
	public void on(UnblockProductEvent event) {
		this.productId = event.getProductId();
		this.orderId = event.getOrderId();
	}
	
	
}
