package iris.ascendcs.ekartshop.commonservice.sagas.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

import lombok.Value;

@Value
public class UnblockProductCommand {

	@TargetAggregateIdentifier
	long productId;
	long orderId;
	long quantity;
	boolean blocked = true;
}
