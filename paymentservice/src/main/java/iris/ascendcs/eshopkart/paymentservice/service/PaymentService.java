package iris.ascendcs.eshopkart.paymentservice.service;

import iris.ascendcs.ekartshop.commonservice.model.response.PaymentDetail;
import iris.ascendcs.eshopkart.paymentservice.model.PaymentRequest;
import iris.ascendcs.eshopkart.paymentservice.model.PaymentResponse;

public interface PaymentService {
	boolean checkPaymentStatus(PaymentDetail detailRequest, Double orderAmount);
	long doPayment(PaymentRequest paymentRequest);
    PaymentResponse getPaymentDetailsByOrderId(String orderId);
}