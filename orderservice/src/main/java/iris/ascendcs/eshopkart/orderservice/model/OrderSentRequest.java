package iris.ascendcs.eshopkart.orderservice.model;

import iris.ascendcs.ekartshop.commonservice.model.response.PaymentDetail;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderSentRequest {

	private long productId;
	private long quantity;
	private String productName;
    private String category;
    
    //payment request fields
    private double orderAmount;
    private PaymentDetail paymentDetails;
    
}
