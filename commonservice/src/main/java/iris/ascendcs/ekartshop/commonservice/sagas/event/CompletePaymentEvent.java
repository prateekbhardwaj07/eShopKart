package iris.ascendcs.ekartshop.commonservice.sagas.event;

import iris.ascendcs.ekartshop.commonservice.model.response.PaymentDetail;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CompletePaymentEvent {
	long paymenId;
	long orderId;
	long productId;
	double amount;
	String status;
	PaymentDetail detail;
}
