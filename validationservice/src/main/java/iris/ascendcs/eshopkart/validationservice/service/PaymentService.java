package iris.ascendcs.eshopkart.validationservice.service;

import iris.ascendcs.ekartshop.commonservice.model.enums.PaymentMode;
import iris.ascendcs.eshopkart.validationservice.model.base.PaymentDetails;
import iris.ascendcs.eshopkart.validationservice.model.external.EKartUserDetails;

public interface PaymentService {
	boolean checkPGStatus();
	boolean checkPaymentMode(PaymentMode mode);
	boolean checkPaymentDetails(PaymentDetails details);
	boolean accountVerfication(PaymentDetails details);
	boolean isFraudTransaction(PaymentDetails details);
	boolean checkFundsAndConfirm(PaymentDetails details, EKartUserDetails userDetails);
}
