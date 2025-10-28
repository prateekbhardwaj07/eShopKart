package iris.ascendcs.ekartshop.commonservice.sagas.event;

import iris.ascendcs.ekartshop.commonservice.model.response.PaymentDetail;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductBlockedEvent {

	long productId;
	long orderId;
	long quantity;
	double orderAmount;
	boolean isBlocked;
	PaymentDetail paymentDetail;
}
