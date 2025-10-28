package iris.ascendcs.eshopkart.paymentservice.service;

import java.time.Instant;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import iris.ascendcs.ekartshop.commonservice.model.enums.PaymentMode;
import iris.ascendcs.ekartshop.commonservice.model.response.PaymentDetail;
import iris.ascendcs.eshopkart.paymentservice.entity.TransactionDetails;
import iris.ascendcs.eshopkart.paymentservice.external.client.ValidationService;
import iris.ascendcs.eshopkart.paymentservice.external.request.PaymentValidationRequest;
import iris.ascendcs.eshopkart.paymentservice.model.PaymentRequest;
import iris.ascendcs.eshopkart.paymentservice.model.PaymentResponse;
import iris.ascendcs.eshopkart.paymentservice.repository.TransactionDetailsRepository;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class PaymentServiceImpl implements PaymentService {

	@Autowired
	ValidationService validationService;

	@Autowired
    private TransactionDetailsRepository transactionDetailsRepository;
	
	@Override
	public boolean checkPaymentStatus(PaymentDetail detailRequest, Double orderAmount) {
		
		PaymentValidationRequest validationRequest = PaymentValidationRequest.builder()
														.amountToCharge(orderAmount)
														.amountToCollect(orderAmount)
														.paymentMode(detailRequest.getPaymentMode())
														.isPartialPayment(false)
														.isNoCostEMI(false)
														.currency("INR")
														.build();
		
		switch(validationRequest.getPaymentMode()) {
			case DEPOSIT:
				validationRequest.setCustomerName(detailRequest.getPaymentRequestMap().get(PaymentMode.DEPOSIT.getPaymentKeys().get(0)));
				break;
				
			case CREDIT_CARD, DEBIT_CARD:
				validationRequest.setGatewayName(detailRequest.getGateway());
				validationRequest.setCustomerName(detailRequest.getPaymentRequestMap().get(PaymentMode.CREDIT_CARD.getPaymentKeys().get(0)));
				validationRequest.setCardNumber(detailRequest.getPaymentRequestMap().get(PaymentMode.CREDIT_CARD.getPaymentKeys().get(1)));
				validationRequest.setCardExpiryDate(detailRequest.getPaymentRequestMap().get(PaymentMode.CREDIT_CARD.getPaymentKeys().get(2)));
				validationRequest.setCvvNumber(detailRequest.getPaymentRequestMap().get(PaymentMode.CREDIT_CARD.getPaymentKeys().get(3)));
				validationRequest.setCardMerchant(detailRequest.getPaymentRequestMap().get(PaymentMode.CREDIT_CARD.getPaymentKeys().get(4)));
				break;
			
			case NETBANKING:
				validationRequest.setGatewayName(detailRequest.getGateway());
				validationRequest.setCustomerId(detailRequest.getPaymentRequestMap().get(PaymentMode.NETBANKING.getPaymentKeys().get(0)));
				validationRequest.setBankAccountNum(detailRequest.getPaymentRequestMap().get(PaymentMode.NETBANKING.getPaymentKeys().get(1)));
				validationRequest.setTxnPIN(detailRequest.getPaymentRequestMap().get(PaymentMode.NETBANKING.getPaymentKeys().get(2)));
				break;
				
			case EMI:
				validationRequest.setGatewayName(detailRequest.getGateway());
				validationRequest.setCustomerName(detailRequest.getPaymentRequestMap().get(PaymentMode.EMI.getPaymentKeys().get(0)));
				validationRequest.setCardNumber(detailRequest.getPaymentRequestMap().get(PaymentMode.EMI.getPaymentKeys().get(1)));
				validationRequest.setCardExpiryDate(detailRequest.getPaymentRequestMap().get(PaymentMode.EMI.getPaymentKeys().get(2)));
				validationRequest.setCvvNumber(detailRequest.getPaymentRequestMap().get(PaymentMode.EMI.getPaymentKeys().get(3)));
				validationRequest.setCardMerchant(detailRequest.getPaymentRequestMap().get(PaymentMode.EMI.getPaymentKeys().get(4)));
				validationRequest.setProcessingFee(Double.parseDouble(detailRequest.getPaymentRequestMap().get(PaymentMode.EMI.getPaymentKeys().get(5))));
				validationRequest.setInterestRate(Double.parseDouble(detailRequest.getPaymentRequestMap().get(PaymentMode.EMI.getPaymentKeys().get(6))));
				validationRequest.setDuration(Integer.parseInt(detailRequest.getPaymentRequestMap().get(PaymentMode.EMI.getPaymentKeys().get(7))));
				break;
				
			case VOUCHER, WALLET:
				break;
			
			case UPI:
				validationRequest.setGatewayName(detailRequest.getGateway());
				validationRequest.setUpiAddress(detailRequest.getPaymentRequestMap().get(PaymentMode.UPI.getPaymentKeys().get(0)));
				break;
				
			default:
				break;
				
		}
		
		String status = validationService.checkPaymentDetails(validationRequest);
		return (status != null && status.equalsIgnoreCase("valid"));
	}
    
    @Override
    public long doPayment(PaymentRequest paymentRequest) {
        log.info("Recording Payment Details: {}", paymentRequest);

        TransactionDetails transactionDetails
                = TransactionDetails.builder()
                .paymentDate(Instant.now())
                .paymentMode(paymentRequest.getPaymentMode().name())
                .paymentStatus("SUCCESS")
                .orderId(paymentRequest.getOrderId())
                .referenceNumber(paymentRequest.getReferenceNumber())
                .amount(paymentRequest.getAmount())
                .build();

        transactionDetailsRepository.save(transactionDetails);

        log.info("Transaction Completed with Id: {}", transactionDetails.getId());

        return transactionDetails.getId();
    }

    @Override
    public PaymentResponse getPaymentDetailsByOrderId(String orderId) {
        log.info("Getting payment details for the Order Id: {}", orderId);

        TransactionDetails transactionDetails
                = transactionDetailsRepository.findByOrderId(Long.valueOf(orderId));

        PaymentResponse paymentResponse
                = PaymentResponse.builder()
                .paymentId(transactionDetails.getId())
                .paymentMode(PaymentMode.valueOf(transactionDetails.getPaymentMode()))
                .paymentDate(transactionDetails.getPaymentDate())
                .orderId(transactionDetails.getOrderId())
                .status(transactionDetails.getPaymentStatus())
                .amount(transactionDetails.getAmount())
                .build();

        return paymentResponse;
    }
    
}
