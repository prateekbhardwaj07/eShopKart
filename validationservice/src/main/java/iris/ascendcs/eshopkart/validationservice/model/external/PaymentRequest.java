package iris.ascendcs.eshopkart.validationservice.model.external;

import iris.ascendcs.ekartshop.commonservice.model.enums.PaymentMode;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaymentRequest {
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
	String bankIFSC;
	String txnPIN;
	boolean isNoCostEMI;
	Double interestRate;
	Double processingFee;
	Integer duration;
	String upiAddress;
	String email;
	
}
