package iris.ascendcs.eshopkart.validationservice.model.base;

import java.util.Map;

import iris.ascendcs.ekartshop.commonservice.model.enums.PaymentMode;

public interface PaymentDetails {
	PaymentMode getPaymentMode();
	Double getAmountCharged();
	Double getAmountCollected();
	boolean isPartialPayment();
	String getCurrency();
	Map<String, String> getPaymentDetails();
}
