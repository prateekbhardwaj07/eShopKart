package iris.ascendcs.eshopkart.orderservice.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.times;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import iris.ascendcs.ekartshop.commonservice.model.enums.PaymentMode;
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

@SpringBootTest
class OrderServiceImplTest {
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private ProductService productService;
    @Mock
    private PaymentService paymentService;
    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    OrderService orderService = new OrderServiceImpl();

    @DisplayName("Get Order - Success")
    @Test
    void test_When_Order_Success(){
        //Mocking
        Order order = getMockOrder();
        Mockito.when(orderRepository.findById(ArgumentMatchers.anyLong()))
                .thenReturn(Optional.of(order));

        Mockito.when(restTemplate.getForObject("http://PRODUCT-SERVICE/product/"+order.getProductId(),
                ProductResponse.class)).thenReturn(getMockProductResponse());

        Mockito.when(restTemplate.getForObject("http://PAYMENT-SERVICE/payment/order/" + order.getOrderId(),
                PaymentResponse.class)).thenReturn(getMockPaymentResponse());

        //Actual
        OrderResponse orderResponse = orderService.getOrderDetails(1);

        //Verification
        Mockito.verify(orderRepository, times(1)).findById(ArgumentMatchers.anyLong());
        Mockito.verify(restTemplate, times(1))
                .getForObject("http://PRODUCT-SERVICE/product/"+order.getProductId(), ProductResponse.class);
        Mockito.verify(restTemplate, times(1))
                .getForObject("http://PAYMENT-SERVICE/payment/order/" + order.getOrderId(), PaymentResponse.class);

        //Assert

        Assertions.assertNotNull(orderResponse);
        Assertions.assertEquals(order.getOrderId(),orderResponse.getOrderId());

    }

    @Test
    @DisplayName("Get Order - Not_Found")
    void test_When_Get_Order_NOT_FOUND_then_Not_Found(){
        //Mocking
        Mockito.when(orderRepository.findById(ArgumentMatchers.anyLong()))
                .thenReturn(Optional.ofNullable(null));

        //Assertions
        CustomException exception = assertThrows(CustomException.class,() -> {
            orderService.getOrderDetails(1);
        });

        assertEquals("NOT_FOUND",exception.getErrorCode());
        assertEquals(404,exception.getStatus());

        //Verification
        Mockito.verify(orderRepository, times(1))
                .findById(anyLong());
    }

    @Test
    @DisplayName("Place Order - Success")
    void test_When_Place_Order_Success(){
        Order order = getMockOrder();
        OrderRequest orderRequest = getMockOrderRequest();

        Mockito.when(productService.reduceQuantity(anyLong(),anyLong()))
                .thenReturn(new ResponseEntity<Void>(HttpStatus.OK));
        Mockito.when(orderRepository.save(any(Order.class)))
                .thenReturn(order);
        Mockito.when(paymentService.doPayment(any(PaymentRequest.class)))
                .thenReturn(new ResponseEntity<Long>(1L,HttpStatus.OK));

        long orderId = orderService.placeOrder(orderRequest);

        Assertions.assertEquals(order.getOrderId(),orderId);

        Mockito.verify(orderRepository,Mockito.times(2))
                .findById(anyLong());
        Mockito.verify(productService,Mockito.times(1))
                .reduceQuantity(anyLong(),anyLong());
        Mockito.verify(paymentService,Mockito.times(1))
                .doPayment(any(PaymentRequest.class));
    }

    @Test
    @DisplayName("Place Order - Payment Failed Scenerio")
    void test_when_Place_Order_Payment_Fails_then_Order_Placed(){
        Order order = getMockOrder();
        OrderRequest orderRequest = getMockOrderRequest();

        Mockito.when(productService.reduceQuantity(anyLong(),anyLong()))
                .thenReturn(new ResponseEntity<Void>(HttpStatus.OK));
        Mockito.when(orderRepository.save(any(Order.class)))
                .thenReturn(order);
        Mockito.when(paymentService.doPayment(any(PaymentRequest.class)))
                .thenThrow(new RuntimeException());

        long orderId = orderService.placeOrder(orderRequest);

        Assertions.assertEquals(order.getOrderId(),orderId);

        Mockito.verify(orderRepository,Mockito.times(2))
                .findById(anyLong());
        Mockito.verify(productService,Mockito.times(1))
                .reduceQuantity(anyLong(),anyLong());
        Mockito.verify(paymentService,Mockito.times(1))
                .doPayment(any(PaymentRequest.class));
    }

    private OrderRequest getMockOrderRequest() {
        return OrderRequest.builder()
                .productId(1)
                .quantity(10)
                .paymentMode(PaymentMode.DEPOSIT)
                .totalAmount(100)
                .build();
    }

    private PaymentResponse getMockPaymentResponse() {
        return PaymentResponse.builder()
                .paymentId(1)
                .paymentDate(Instant.now())
                .paymentMode(PaymentMode.DEPOSIT)
                .amount(200)
                .orderId(1)
                .status("ACCEPTED")
                .build();
    }

    private ProductResponse getMockProductResponse() {
        return ProductResponse.builder()
                .productId(2)
                .productName("iphone")
                .price(100)
                .quantity(200)
                .build();
    }

    private Order getMockOrder() {
        return Order.builder()
                .orderStatus("PLACED")
                .orderDate(Instant.now())
                .orderId(1)
                .amount(1000)
                .quantity(200)
                .productId(2)
                .build();
    }
}