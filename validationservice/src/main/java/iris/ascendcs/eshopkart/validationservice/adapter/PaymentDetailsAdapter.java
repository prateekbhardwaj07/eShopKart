package iris.ascendcs.eshopkart.validationservice.adapter;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Component;

import iris.ascendcs.ekartshop.commonservice.model.enums.PaymentMode;
import iris.ascendcs.eshopkart.validationservice.model.base.PaymentDetails;
import iris.ascendcs.eshopkart.validationservice.model.external.PaymentRequest;

@Component
public class PaymentDetailsAdapter implements PaymentDetails {
	private PaymentRequest request;

	public PaymentDetailsAdapter(PaymentRequest paymentRequest) {
		this.request = paymentRequest;
	}

	@Override
	public PaymentMode getPaymentMode() {
		return request.getPaymentMode();
	}

	@Override
	public Double getAmountCharged() {
		return request.getAmountToCharge();
	}

	@Override
	public Double getAmountCollected() {
		return request.getAmountToCollect();
	}

	@Override
	public boolean isPartialPayment() {
		return request.isPartialPayment();
	}

	@Override
	public String getCurrency() {
		return request.getCurrency();
	}

	@Override
	public Map<String, String> getPaymentDetails() {
		Map<String, String> detailsMap = new HashMap<>();
		switch(request.getPaymentMode()) {
			case DEPOSIT:
				break;
			case CREDIT_CARD:
			case DEBIT_CARD:
				detailsMap.putAll(Map.ofEntries(
									Map.entry("cardNumber", request.getCardNumber()), 
									Map.entry("merchant", request.getCardMerchant()),
									Map.entry("holder", request.getCustomerName()),
									Map.entry("expiryDate", request.getCardExpiryDate()),
									Map.entry("cvv", request.getCvvNumber())
				));
				break;
			case NETBANKING:
				detailsMap.putAll(Map.ofEntries(
									Map.entry("customerID", request.getCustomerId()), 
									Map.entry("bankIFSC", request.getBankIFSC()),
									Map.entry("userTXNPin", request.getTxnPIN())
				));
				break;
			case EMI:
				detailsMap.putAll(Map.ofEntries(
									Map.entry("cardNumber",  request.getCardNumber()), 
									Map.entry("merchant", request.getCardMerchant()),
									Map.entry("holder", request.getCustomerName()),
									Map.entry("expiryDate", request.getCardExpiryDate()),
									Map.entry("cvv", request.getCvvNumber()),
									Map.entry("isNoCost", String.valueOf(request.isNoCostEMI())),
									Map.entry("processingFee", String.valueOf(request.getProcessingFee())),
									Map.entry("interestRate", String.valueOf(request.getInterestRate()))
					));
				break;
			default:
				break;
		}
		return detailsMap;
	}
}
