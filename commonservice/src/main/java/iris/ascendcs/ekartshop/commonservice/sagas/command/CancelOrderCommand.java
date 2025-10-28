package iris.ascendcs.ekartshop.commonservice.sagas.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

import lombok.Value;

@Value
public class CancelOrderCommand {

	@TargetAggregateIdentifier
	long orderId;
	String orderStatus = "CANCELLED";
}
