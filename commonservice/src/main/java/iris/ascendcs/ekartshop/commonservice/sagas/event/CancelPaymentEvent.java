package iris.ascendcs.ekartshop.commonservice.sagas.event;

import lombok.Data;

@Data
public class CancelPaymentEvent {

	long paymenId;
	long orderId;
	long productId;
	String status = "CANCELLED";
}
