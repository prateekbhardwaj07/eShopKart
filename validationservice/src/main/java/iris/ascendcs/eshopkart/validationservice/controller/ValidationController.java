package iris.ascendcs.eshopkart.validationservice.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import iris.ascendcs.ekartshop.commonservice.model.enums.PaymentMode;
import iris.ascendcs.eshopkart.validationservice.enums.PaymentGateway;
import iris.ascendcs.eshopkart.validationservice.model.external.PaymentRequest;
import iris.ascendcs.eshopkart.validationservice.service.GatewayService;

@RestController
@RequestMapping("/validate")
public class ValidationController {

	@Autowired
	GatewayService gatewayService;
	
	@GetMapping("/getPGChannels")
	public List<String> getAvailableGateways() {
		List<String> gateways = new ArrayList<>();
		gateways.addAll(gatewayService.getAvailableGateway());
		return gateways;
		
	}
	@GetMapping("/getPaymentMode/{gateway}")
	public List<PaymentMode> getAvailableModes(@PathVariable String gateway){
		List<PaymentMode> paymentModes = new ArrayList<PaymentMode>();
		paymentModes.addAll(gatewayService.getAvailableModes(PaymentGateway.valueOf(gateway.toUpperCase())));
		return paymentModes;
	}
	
	@PostMapping("/checkPayment")
	public String checkPaymentDetails(@RequestBody PaymentRequest paymentRequest) {
		String status = "invalid";
		if(gatewayService.checkPaymentDetails(paymentRequest)) status = "valid";
		return status;
	}
	
}
