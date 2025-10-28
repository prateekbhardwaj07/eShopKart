package iris.ascendcs.ekartshop.commonservice.model.response;

import java.util.Map;

import iris.ascendcs.ekartshop.commonservice.model.enums.PaymentMode;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PaymentDetail {
	String gateway;
	PaymentMode paymentMode;
	Map<String, String> paymentRequestMap;

}
