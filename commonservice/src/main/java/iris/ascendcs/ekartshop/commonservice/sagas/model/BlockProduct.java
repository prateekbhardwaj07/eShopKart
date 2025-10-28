package iris.ascendcs.ekartshop.commonservice.sagas.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BlockProduct {

	Long productId;
	Long orderId;
	Long quantity;
	boolean isBlocked;
	double totalAmount;
	
}
