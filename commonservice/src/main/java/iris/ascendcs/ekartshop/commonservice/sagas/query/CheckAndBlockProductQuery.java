package iris.ascendcs.ekartshop.commonservice.sagas.query;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CheckAndBlockProductQuery {

	Long orderId;
	Long productId;
	Long quantity;
}
