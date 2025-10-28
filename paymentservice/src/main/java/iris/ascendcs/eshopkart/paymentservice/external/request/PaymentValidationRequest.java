package iris.ascendcs.eshopkart.paymentservice.external.request;


import iris.ascendcs.ekartshop.commonservice.model.enums.PaymentMode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentValidationRequest {
	String gatewayName;
	Double amountToCharge;
	Double amountToCollect;
	boolean isPartialPayment;
	PaymentMode paymentMode;
	String currency;
	
	String cardNumber;
	String cardExpiryDate;
	String cvvNumber;
	String cardMerchant;
	boolean is3DSecure;
	String customerName;
	String customerId;
	String bankAccountNum;
	String txnPIN;
	boolean isNoCostEMI;
	Double interestRate;
	Double processingFee;
	Integer duration;
	String upiAddress;
	
}

