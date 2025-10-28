package iris.ascendcs.ekartshop.commonservice.sagas.event;

import lombok.Data;

@Data
public class UnblockProductEvent {

	long productId;
	long orderId;
	long quantity;
	boolean blocked = true;

}
