package iris.ascendcs.ekartshop.commonservice.sagas.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CompletedOrderEvent {

	long orderId;
	long paymentId;
	String paymentStatus;
	String paymentMode;
	double amount;
}
