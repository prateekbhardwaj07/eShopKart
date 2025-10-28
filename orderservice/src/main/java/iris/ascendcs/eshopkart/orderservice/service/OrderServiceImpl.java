package iris.ascendcs.eshopkart.orderservice.service;

import java.time.Instant;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import iris.ascendcs.eshopkart.orderservice.entity.Order;
import iris.ascendcs.eshopkart.orderservice.exception.CustomException;
import iris.ascendcs.eshopkart.orderservice.external.client.PaymentService;
import iris.ascendcs.eshopkart.orderservice.external.client.ProductService;
import iris.ascendcs.eshopkart.orderservice.external.request.PaymentRequest;
import iris.ascendcs.eshopkart.orderservice.external.response.PaymentResponse;
import iris.ascendcs.eshopkart.orderservice.external.response.ProductResponse;
import iris.ascendcs.eshopkart.orderservice.model.OrderRequest;
import iris.ascendcs.eshopkart.orderservice.model.OrderResponse;
import iris.ascendcs.eshopkart.orderservice.repository.OrderRepository;
import lombok.extern.log4j.Log4j2;

@Service
@Log4j2
public class OrderServiceImpl implements OrderService{

    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private ProductService productService;
    @Autowired
    private PaymentService paymentService;
    @Autowired
    private RestTemplate restTemplate;
    
    @Override
    public long placeOrder(OrderRequest orderRequest) {

        //Order Entity -> Save the data with Status Order Created
        //Product Service - Block Products (Reduce the Quantity)
        //Payment Service -> Payments -> Success-> COMPLETE, Else
        //CANCELLED

        log.info("placing order request {}",orderRequest);

        productService.reduceQuantity(orderRequest.getProductId(), orderRequest.getQuantity());

        Order order = Order.builder().
                amount(orderRequest.getTotalAmount()).
                productId(orderRequest.getProductId()).
                orderStatus("CREATED").
                orderDate(Instant.now()).
                quantity(orderRequest.getQuantity()).build();
        order = orderRepository.save(order);

        log.info("Calling Payment Service to complete payment");

        PaymentRequest paymentRequest = PaymentRequest.builder().
                orderId(order.getOrderId()).
                paymentMode(orderRequest.getPaymentMode()).
                amount(order.getAmount()).
                build();

        String orderStatus = null;
        try{
            paymentService.doPayment(paymentRequest);
            log.info("Payment done successfully. Changing order status");
            orderStatus = "PLACED";
        }
        catch(Exception ex){
            log.error("Payment Failed with exception ",ex);
            orderStatus = "PAYMENT_FAILED";
        }

        order.setOrderStatus(orderStatus);
        orderRepository.save(order);

        log.info("Order Placed Successfully with Order Id: {}",order.getOrderId());
        return order.getOrderId();

    }

    @Override
    public OrderResponse getOrderDetails(long orderId) {
        log.info("Get order details for order Id : {}",orderId);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new CustomException("Order not found","NOT_FOUND",404));

        log.info("Invoking Product Service To Fetch Product for id: {}",order.getProductId());
        ProductResponse productResponse =
                restTemplate.getForObject("http://PRODUCT-SERVICE/product/"+order.getProductId(),
                        ProductResponse.class);

        log.info("Getting payment information form the payment Service");
        PaymentResponse paymentResponse
                = restTemplate.getForObject("http://PAYMENT-SERVICE/payment/order/" + order.getOrderId(),
                PaymentResponse.class);

        OrderResponse.ProductDetails productDetails = OrderResponse.ProductDetails.builder()
                .productName(productResponse.getProductName())
                .productId(productResponse.getProductId())
                .build();

        OrderResponse.PaymentDetails paymentDetails = OrderResponse.PaymentDetails.builder()
                .paymentId(paymentResponse.getPaymentId())
                .paymentDate(paymentResponse.getPaymentDate())
                .paymentMode(paymentResponse.getPaymentMode())
                .paymentStatus(paymentResponse.getStatus())
                .build();

        OrderResponse orderResponse = OrderResponse.builder()
                .orderId(orderId)
                .orderStatus(order.getOrderStatus())
                .amount(order.getAmount())
                .orderDate(order.getOrderDate())
                .productDetails(productDetails)
                .paymentDetails(paymentDetails)
                .build();


        return orderResponse;
    }

    
    
}
