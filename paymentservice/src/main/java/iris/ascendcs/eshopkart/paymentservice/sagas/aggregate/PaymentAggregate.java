package iris.ascendcs.eshopkart.paymentservice.sagas.aggregate;

import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import iris.ascendcs.ekartshop.commonservice.model.response.PaymentDetail;
import iris.ascendcs.ekartshop.commonservice.sagas.command.CancelPaymentCommand;
import iris.ascendcs.ekartshop.commonservice.sagas.command.CompletePaymentCommand;
import iris.ascendcs.ekartshop.commonservice.sagas.event.CancelPaymentEvent;
import iris.ascendcs.ekartshop.commonservice.sagas.event.CompletePaymentEvent;

@Aggregate
public class PaymentAggregate {

	@AggregateIdentifier
	long paymenId;
	long orderId;
	double amount;
	String status;
	PaymentDetail detail;
	
	public PaymentAggregate() {}
	
	@CommandHandler
	public PaymentAggregate(CompletePaymentCommand command) {
		CompletePaymentEvent completePaymentEvent = 
				new CompletePaymentEvent(command.getPaymenId(), command.getOrderId(), command.getProductId(),
						command.getAmount(), command.getStatus(), command.getDetail());
		AggregateLifecycle.apply(completePaymentEvent);
	}
	
	@EventSourcingHandler
	public void on(CompletePaymentEvent event) {
		this.paymenId = event.getPaymenId();
		this.orderId = event.getOrderId();
		this.amount = event.getAmount();
		this.status = event.getStatus();
		this.detail = event.getDetail();
	}
	
	@CommandHandler
	public void handle(CancelPaymentCommand command) {
		CancelPaymentEvent cancelPaymentEvent = 
				new CancelPaymentEvent();
		cancelPaymentEvent.setOrderId(command.getOrderId());
		cancelPaymentEvent.setPaymenId(command.getPaymenId());
		cancelPaymentEvent.setProductId(command.getProductId());

		AggregateLifecycle.apply(cancelPaymentEvent);
	}
	
	@EventSourcingHandler
	public void on(CancelPaymentEvent event) {
		this.paymenId = event.getPaymenId();
		this.orderId = event.getOrderId();
		this.status = event.getStatus();
	}
	
	
}
