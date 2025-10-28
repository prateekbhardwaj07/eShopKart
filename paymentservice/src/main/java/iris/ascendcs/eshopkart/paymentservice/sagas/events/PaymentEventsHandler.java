package iris.ascendcs.eshopkart.paymentservice.sagas.events;

import org.axonframework.eventhandling.EventHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import iris.ascendcs.ekartshop.commonservice.sagas.event.CancelPaymentEvent;
import iris.ascendcs.ekartshop.commonservice.sagas.event.CompletePaymentEvent;
import iris.ascendcs.eshopkart.paymentservice.entity.TransactionDetails;
import iris.ascendcs.eshopkart.paymentservice.model.PaymentRequest;
import iris.ascendcs.eshopkart.paymentservice.repository.TransactionDetailsRepository;
import iris.ascendcs.eshopkart.paymentservice.service.PaymentService;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class PaymentEventsHandler {

	@Autowired
	private PaymentService paymentService;
	
	@Autowired 
	private TransactionDetailsRepository repository;
	
	@EventHandler
	public void on(CompletePaymentEvent completePaymentEvent) {
		boolean checkPayment = 
				paymentService.checkPaymentStatus(completePaymentEvent.getDetail(), completePaymentEvent.getAmount());
		
		if(checkPayment) {
			PaymentRequest request = PaymentRequest.builder()
										.amount(Double.valueOf(completePaymentEvent.getAmount()).longValue())
										.orderId(completePaymentEvent.getOrderId())
										.paymentMode(completePaymentEvent.getDetail().getPaymentMode())
										.referenceNumber(completePaymentEvent.getOrderId()+"")
										.build();
			long paymentId = paymentService.doPayment(request);
			log.info("payment processed with payment Id : {}", paymentId);
			completePaymentEvent.setPaymenId(paymentId);
		}
		else {
			completePaymentEvent.setStatus("INVALID");
			completePaymentEvent.setPaymenId(-1);
		}	
	}
	
	@EventHandler
	public void on(CancelPaymentEvent cancelPaymentEvent) {
		TransactionDetails details = TransactionDetails.builder()
				.orderId(cancelPaymentEvent.getOrderId())
				.paymentStatus(cancelPaymentEvent.getStatus())
				.amount(0l)
				.build();
		repository.save(details);
	}
}
