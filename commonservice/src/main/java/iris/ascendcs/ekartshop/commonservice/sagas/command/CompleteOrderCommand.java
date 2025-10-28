package iris.ascendcs.ekartshop.commonservice.sagas.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

import lombok.Builder;
import lombok.Data;
@Data
@Builder
public class CompleteOrderCommand {
	@TargetAggregateIdentifier
	long orderId;
	long paymentId;
	String paymentStatus;
	String paymentMode;
	Double amount;
	
}
