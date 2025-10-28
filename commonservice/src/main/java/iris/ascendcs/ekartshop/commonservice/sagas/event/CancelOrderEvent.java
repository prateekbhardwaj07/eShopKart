package iris.ascendcs.ekartshop.commonservice.sagas.event;

import lombok.Data;

@Data
public class CancelOrderEvent {

	long orderId;
	String orderStatus = "CANCELLED";
}
