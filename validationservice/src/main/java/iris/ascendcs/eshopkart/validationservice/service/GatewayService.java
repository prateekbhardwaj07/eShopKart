package iris.ascendcs.eshopkart.validationservice.service;

import java.util.List;

import iris.ascendcs.ekartshop.commonservice.model.enums.PaymentMode;
import iris.ascendcs.eshopkart.validationservice.enums.PaymentGateway;
import iris.ascendcs.eshopkart.validationservice.model.external.PaymentRequest;

public interface GatewayService {

	List<String> getAvailableGateway();
	PaymentService getPaymentService(PaymentGateway gateway);
	List<PaymentMode> getAvailableModes(PaymentGateway gateway);
	boolean checkPaymentDetails(PaymentRequest request);
	
}
