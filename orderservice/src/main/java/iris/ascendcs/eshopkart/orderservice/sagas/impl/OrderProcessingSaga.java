package iris.ascendcs.eshopkart.orderservice.sagas.impl;

import java.util.Random;

import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.modelling.saga.EndSaga;
import org.axonframework.modelling.saga.SagaEventHandler;
import org.axonframework.modelling.saga.SagaLifecycle;
import org.axonframework.modelling.saga.StartSaga;
import org.axonframework.queryhandling.QueryGateway;
import org.axonframework.spring.stereotype.Saga;

import iris.ascendcs.ekartshop.commonservice.sagas.command.BlockProductCommand;
import iris.ascendcs.ekartshop.commonservice.sagas.command.CancelOrderCommand;
import iris.ascendcs.ekartshop.commonservice.sagas.command.CancelPaymentCommand;
import iris.ascendcs.ekartshop.commonservice.sagas.command.CompleteOrderCommand;
import iris.ascendcs.ekartshop.commonservice.sagas.command.CompletePaymentCommand;
import iris.ascendcs.ekartshop.commonservice.sagas.command.UnblockProductCommand;
import iris.ascendcs.ekartshop.commonservice.sagas.event.CancelOrderEvent;
import iris.ascendcs.ekartshop.commonservice.sagas.event.CancelPaymentEvent;
import iris.ascendcs.ekartshop.commonservice.sagas.event.CompletePaymentEvent;
import iris.ascendcs.ekartshop.commonservice.sagas.event.CompletedOrderEvent;
import iris.ascendcs.ekartshop.commonservice.sagas.event.ProductBlockedEvent;
import iris.ascendcs.ekartshop.commonservice.sagas.event.UnblockProductEvent;
import iris.ascendcs.ekartshop.commonservice.sagas.model.BlockProduct;
import iris.ascendcs.ekartshop.commonservice.sagas.query.CheckAndBlockProductQuery;
import iris.ascendcs.eshopkart.orderservice.sagas.event.OrderCreatedEvent;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;

@Saga
@Slf4j
public class OrderProcessingSaga {
	
	@Inject
	private transient CommandGateway commandGateway;
	
	@Inject
	private transient QueryGateway queryGateway;
	
	public OrderProcessingSaga() {}
	
	
	@StartSaga
	@SagaEventHandler(associationProperty = "orderId")
	public void handle(OrderCreatedEvent event) {
		log.info("OrderCreatedEvent handler in Saga for Order Id : {}", event.getOrderId());
		try {
			CheckAndBlockProductQuery query = 
					new CheckAndBlockProductQuery(event.getOrderId(), event.getProductId(),event.getQuantity());
			
			BlockProduct product = null;
			try {
				product = queryGateway.query(query, 
						ResponseTypes.instanceOf(BlockProduct.class)).join();
			}
			catch(Exception ex) {
				log.error(ex.getMessage());
				// start compensating transaction
				cancelOrderCommand(event);
			}
			BlockProductCommand blockCommand = BlockProductCommand.builder()
					.orderId(product.getProductId())
					.productId(product.getProductId())
					.quantity(product.getQuantity())
					.isBlocked(product.isBlocked())
					.totalPrice(product.getTotalAmount())
					.paymentDetail(event.getPaymentDetail())
					.build();
			
			commandGateway.sendAndWait(blockCommand);
		}
		catch(Exception ex) {
			// start compensating transaction
			cancelOrderCommand(event);
		}
	}


	@SagaEventHandler(associationProperty = "productId")
	private void handle(ProductBlockedEvent event) {
		log.info("ProductBlocked handler in Saga for Product Id : {}", event.getProductId());
		long paymentId = new Random().nextLong();
		try {
			
			CompletePaymentCommand paymentCommand = CompletePaymentCommand.builder()
					.orderId(event.getOrderId())
					.paymenId(paymentId)
					.productId(event.getProductId())
					.amount(event.getOrderAmount())
					.detail(event.getPaymentDetail())
					.status("NEW")
					.build();
			
			commandGateway.send(paymentCommand);
		}
		catch(Exception ex) {
			// start compensating transaction
			unblockProductCommand(event);
		}
	}
	
	@SagaEventHandler(associationProperty = "paymentId")
	private void handle(CompletePaymentEvent event) {
		log.info("CompletePaymentEvent handler in Saga for Payment Id : {}", event.getPaymenId());
		try {
			CompleteOrderCommand completeOrderCommand = CompleteOrderCommand.builder()
					.orderId(event.getOrderId())
					.paymentId(event.getPaymenId())
					.paymentMode(event.getDetail().getPaymentMode().name())
					.paymentStatus(event.getStatus())
					.amount(event.getAmount())
					.build();
			
			commandGateway.send(completeOrderCommand);
		}
		catch(Exception ex) {
			// start compensating transaction
			cancelPaymentCommand(event);
		}
	}
	
	@SagaEventHandler(associationProperty = "orderId")
	@EndSaga
	private void handle(CompletedOrderEvent event) {
		log.info("CompletedOrderEvent handler in Saga for Order Id : {}", event.getOrderId());
		log.info("Order Flow Completed, SAGA ENDS HERE");
	}
	
	@SagaEventHandler(associationProperty = "orderId")
	@EndSaga
	private void handle(CancelOrderEvent event) {
		log.info("CancelOrderEvent handler in Saga for Order Id : {}", event.getOrderId());
	}
	
	@SagaEventHandler(associationProperty = "productId")
	private void handle(UnblockProductEvent event) {
		log.info("UnblockProductEvent handler in Saga for Product Id : {}", event.getProductId());
		OrderCreatedEvent createOrderEvent = new OrderCreatedEvent();
		
		createOrderEvent.setOrderId(event.getOrderId());
		createOrderEvent.setProductId(event.getProductId());
		
		cancelOrderCommand(createOrderEvent);
	}
	
	@SagaEventHandler(associationProperty = "productId")
	private void handle(CancelPaymentEvent event) {
		log.info("CancelPaymentEvent handler in Saga for Product Id : {}", event.getProductId());
		ProductBlockedEvent blockedEvent = new ProductBlockedEvent();
		
		blockedEvent.setOrderId(event.getOrderId());
		blockedEvent.setProductId(event.getProductId());
		
		unblockProductCommand(blockedEvent);
	}
	
	
	
	private void endSagaBeforeBlock() {
		SagaLifecycle.end();
	}
	
	private void cancelOrderCommand(OrderCreatedEvent event) {
		CancelOrderCommand command = new CancelOrderCommand(event.getOrderId());
		commandGateway.send(command);
	}

	
	private void unblockProductCommand(ProductBlockedEvent event) {
		UnblockProductCommand unblockCommand = 
				new UnblockProductCommand(event.getProductId(), event.getOrderId(), event.getQuantity());
		commandGateway.send(unblockCommand);
	}
	
	private void cancelPaymentCommand(CompletePaymentEvent event) {
		CancelPaymentCommand cancelPaymentCommand = 
				new CancelPaymentCommand(event.getPaymenId(), event.getOrderId(), event.getProductId());
		commandGateway.send(cancelPaymentCommand);
	}
}
