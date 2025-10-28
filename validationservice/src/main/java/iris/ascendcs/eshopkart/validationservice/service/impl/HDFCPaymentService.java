package iris.ascendcs.eshopkart.validationservice.service.impl;

import org.springframework.stereotype.Service;

import iris.ascendcs.eshopkart.validationservice.enums.PaymentGateway;
import iris.ascendcs.ekartshop.commonservice.model.enums.PaymentMode;
import iris.ascendcs.eshopkart.validationservice.model.base.PaymentDetails;
import iris.ascendcs.eshopkart.validationservice.model.external.EKartUserDetails;
import iris.ascendcs.eshopkart.validationservice.service.PaymentService;

@Service
public class HDFCPaymentService implements PaymentService {

	private PaymentGateway gatewayInstance;
	
	public HDFCPaymentService() {
		this.gatewayInstance = PaymentGateway.HDFC_MOTO;
	}

	@Override
	public boolean checkPGStatus() {
		boolean isAvailable = false;
		// check gateway channel for its status
		// return true/false based on response;
		return isAvailable;
	}
	
	@Override
	public boolean checkPaymentMode(PaymentMode mode) {
		// check gateway channel with payment mode for its status
		// return true/false based on response;
		return false;
	
	}

	@Override
	public boolean checkPaymentDetails(PaymentDetails details) {
		boolean validDetails = false;
		// call gateway channel with payment mode and payment details
		// return true/false based on response
		return validDetails;
	}
	
	@Override
	public boolean accountVerfication(PaymentDetails details) {
		// call gateway channel with payment mode and payment details
		// return true/false based on response
		return false;
	}

	@Override
	public boolean isFraudTransaction(PaymentDetails details) {
		// call gateway channel with payment mode and payment details
		// return true/false based on response
		return false;
	}

	@Override
	public boolean checkFundsAndConfirm(PaymentDetails details, EKartUserDetails userDetails) {
		// call gateway channel with payment mode and payment details
		// return true/false based on response
		return false;
	}


}
