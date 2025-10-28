package iris.ascendcs.eshopkart.validationservice.model.impl;

import java.util.Map;

import iris.ascendcs.ekartshop.commonservice.model.enums.PaymentMode;
import iris.ascendcs.eshopkart.validationservice.model.base.PaymentDetails;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreditCardPaymentDetails implements PaymentDetails {

	Double amountCharged;
	Double amountCollected;
	boolean isPartialPayment;
	String currency;
	String cardNumber;
	String cardHolderName;
	String cvvNumber;
	String cardExpiryDate;
	String cardMerchant;
	
	@Override
	public PaymentMode getPaymentMode() {
		return PaymentMode.CREDIT_CARD;
	}

	@Override
	public Double getAmountCharged() {
		return amountCharged;
	}

	@Override
	public Double getAmountCollected() {
		return amountCollected;
	}

	@Override
	public boolean isPartialPayment() {
		return false;
	}

	@Override
	public String getCurrency() {
		return currency;
	}
	
	@Override
	public Map<String, String> getPaymentDetails(){
		return Map.ofEntries(
				Map.entry("cardNumber", cardNumber), 
				Map.entry("merchant", cardMerchant),
				Map.entry("holder", cardHolderName),
				Map.entry("expiryDate", cardExpiryDate),
				Map.entry("cvv", cvvNumber)
				);
	}

}
