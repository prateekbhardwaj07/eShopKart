package iris.ascendcs.ekartshop.commonservice.sagas.command;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

import iris.ascendcs.ekartshop.commonservice.model.response.PaymentDetail;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CompletePaymentCommand {
	@TargetAggregateIdentifier
	long paymenId;
	long orderId;
	long productId;
	double amount;
	String status;
	PaymentDetail detail;
}
