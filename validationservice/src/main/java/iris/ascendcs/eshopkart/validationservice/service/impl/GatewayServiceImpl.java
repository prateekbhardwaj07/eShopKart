package iris.ascendcs.eshopkart.validationservice.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import iris.ascendcs.ekartshop.commonservice.model.enums.PaymentMode;
import iris.ascendcs.eshopkart.validationservice.adapter.PaymentDetailsAdapter;
import iris.ascendcs.eshopkart.validationservice.enums.PaymentGateway;
import iris.ascendcs.eshopkart.validationservice.model.base.PaymentDetails;
import iris.ascendcs.eshopkart.validationservice.model.external.EKartUserDetails;
import iris.ascendcs.eshopkart.validationservice.model.external.PaymentRequest;
import iris.ascendcs.eshopkart.validationservice.service.GatewayService;
import iris.ascendcs.eshopkart.validationservice.service.PaymentService;

@Service
public class GatewayServiceImpl implements GatewayService {

	@Autowired
	PaymentDetailsAdapter adapter;
	
	@Override
	public PaymentService getPaymentService(PaymentGateway gateway) {
		PaymentService instance = null;
		switch(gateway)
		{
			case HDFC_MOTO:  instance = new HDFCPaymentService(); break;
			case PAYPAL:  instance = new HDFCPaymentService(); break;
			case PAYTM:  instance = new HDFCPaymentService(); break;
			case CCAVENUE:  instance = new HDFCPaymentService(); break;
			case STRIPE:  instance = new HDFCPaymentService(); break;
			default: instance = new HDFCPaymentService(); break;
		}
		return instance;
	}
	
	@Override
	public List<String> getAvailableGateway(){
		List<String> gateways = new ArrayList<>();
		for(PaymentGateway gateway : PaymentGateway.values()) {
			if(getPaymentService(gateway).checkPGStatus()) gateways.add(gateway.name());
		}
		return gateways;
	}
	
	@Override
	public List<PaymentMode> getAvailableModes(PaymentGateway gateway){
		List<PaymentMode> modes = new ArrayList<>();
		for(PaymentMode mode : PaymentMode.values()) {
			if(getPaymentService(gateway).checkPaymentMode(mode)) modes.add(mode);
		}
		return modes;
	}

	@Override
	public boolean checkPaymentDetails(PaymentRequest paymentReuest) {
		boolean validRequest = false;
		
		PaymentGateway gateway = PaymentGateway.valueOf(paymentReuest.getGatewayName().toUpperCase());
		PaymentDetails details = (PaymentDetails) adapter;
		EKartUserDetails userDetails = EKartUserDetails.builder()
											.username(paymentReuest.getCustomerName())
											.email(paymentReuest.getEmail())
											.build();
		
		PaymentService paymentService = getPaymentService(gateway);
		
		if(paymentService.checkPaymentDetails(details) 
				&& paymentService.accountVerfication(details) 
				&& paymentService.isFraudTransaction(details) 
				&& paymentService.checkFundsAndConfirm(details, userDetails)) {
			validRequest = true;
		}
		return validRequest;
	}
	
	

}
