package iris.ascendcs.ekartshop.commonservice.sagas.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

import lombok.Value;

@Value
public class CancelPaymentCommand {

	@TargetAggregateIdentifier
	long paymenId;
	long orderId;
	long productId;
	String status = "CANCELLED";

}
