package iris.ascendcs.eshopkart.validationservice.model.impl;

import java.util.Map;

import iris.ascendcs.ekartshop.commonservice.model.enums.PaymentMode;
import iris.ascendcs.eshopkart.validationservice.model.base.PaymentDetails;

public class EMIPaymentDetails implements PaymentDetails {
	Double amountCharged;
	Double amountCollected;
	Double processingFee;
	Double interestRate;
	boolean isPartialPayment;
	boolean isNoCostEMI;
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
		return amountCharged + processingFee + (interestRate * amountCharged * 0.01);
	}

	@Override
	public boolean isPartialPayment() {
		return true;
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
				Map.entry("cvv", cvvNumber),
				Map.entry("isNoCost", String.valueOf(isNoCostEMI)),
				Map.entry("processingFee", String.valueOf(processingFee)),
				Map.entry("interestRate", String.valueOf(interestRate))
				);
	}


}
