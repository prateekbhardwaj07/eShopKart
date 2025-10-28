package iris.ascendcs.ekartshop.commonservice.sagas.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

import iris.ascendcs.ekartshop.commonservice.model.response.PaymentDetail;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BlockProductCommand {
	@TargetAggregateIdentifier
	long productId;
	long orderId;
	long quantity;
	boolean isBlocked;
	double totalPrice;
	PaymentDetail paymentDetail;
}
