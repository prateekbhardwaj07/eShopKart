package iris.ascendcs.eshopkart.validationservice.model.impl;

import java.util.Map;

import iris.ascendcs.ekartshop.commonservice.model.enums.PaymentMode;
import iris.ascendcs.eshopkart.validationservice.model.base.PaymentDetails;

public class NetbankingPaymentDetails implements PaymentDetails {
	Double amountCharged;
	Double amountCollected;
	boolean isPartialPayment;
	String currency;
	String userCustomerID;
	String userBankIFSC;
	String userTXNPin;
	
	@Override
	public PaymentMode getPaymentMode() {
		return PaymentMode.DEBIT_CARD;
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
				Map.entry("customerID", userCustomerID), 
				Map.entry("bankIFSC", userBankIFSC),
				Map.entry("userTXNPin", userTXNPin)
				);
	}


}
