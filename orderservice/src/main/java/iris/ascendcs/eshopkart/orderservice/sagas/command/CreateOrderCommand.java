package iris.ascendcs.eshopkart.orderservice.sagas.command;

import java.time.Instant;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

import iris.ascendcs.ekartshop.commonservice.model.response.PaymentDetail;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class CreateOrderCommand {

	@TargetAggregateIdentifier
    private long orderId;
    private long productId;
    private long quantity;
    private Instant orderDate;
    private String orderStatus;
    private double amount;
    private PaymentDetail paymentDetail;
}
