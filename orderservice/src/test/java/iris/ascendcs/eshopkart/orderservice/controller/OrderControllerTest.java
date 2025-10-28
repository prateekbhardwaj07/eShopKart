package iris.ascendcs.eshopkart.orderservice.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.Charset;
import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.util.StreamUtils;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;

import iris.ascendcs.ekartshop.commonservice.model.enums.PaymentMode;
import iris.ascendcs.eshopkart.orderservice.OrderServiceConfig;
import iris.ascendcs.eshopkart.orderservice.entity.Order;
import iris.ascendcs.eshopkart.orderservice.model.OrderRequest;
import iris.ascendcs.eshopkart.orderservice.model.OrderResponse;
import iris.ascendcs.eshopkart.orderservice.repository.OrderRepository;
import iris.ascendcs.eshopkart.orderservice.service.OrderService;

@SpringBootTest
@EnableConfigurationProperties
@AutoConfigureMockMvc
@ContextConfiguration(classes = { OrderServiceConfig.class})
class OrderControllerTest {

    @Autowired
    private OrderService orderService;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private MockMvc mockMvc;
    static WireMockExtension wireMockServer
            = WireMockExtension.newInstance()
            .options(WireMockConfiguration.wireMockConfig().port(8080))
            .build();

    private ObjectMapper objectMapper = new ObjectMapper()
            .findAndRegisterModules()
            .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS,false)
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,false);

    @BeforeEach
    void setup() throws IOException {
        getProductDetailsResponse();
        doPayment();
        getPaymentDetails();
        reduceQuantity();
    }

    private void reduceQuantity() {
        wireMockServer.stubFor(WireMock.put(WireMock.urlMatching("/payment"))
                .willReturn(WireMock.aResponse()
                        .withStatus(HttpStatus.OK.value())
                        .withHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                ));
    }

    private void getPaymentDetails() throws IOException {
        wireMockServer.stubFor(WireMock.get(WireMock.urlMatching("/payment/.*"))
                .willReturn(WireMock.aResponse()
                        .withStatus(HttpStatus.OK.value())
                        .withHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                        .withBody(
                                StreamUtils.copyToString(
                                        OrderControllerTest.class
                                                .getClassLoader()
                                                .getResourceAsStream("mock/GetPayment.json"),
                                        Charset.defaultCharset()
                                )
                        )));
    }

    private void doPayment() {
        wireMockServer.stubFor(WireMock.post(WireMock.urlEqualTo("/payment"))
                .willReturn(WireMock.aResponse()
                        .withStatus(HttpStatus.OK.value())
                        .withHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                ));
    }

    private void getProductDetailsResponse() throws IOException {
        wireMockServer.stubFor(WireMock.get("/product/1")
                .willReturn(WireMock.aResponse()
                        .withStatus(HttpStatus.OK.value())
                        .withHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                        .withBody(StreamUtils.copyToString(
                                OrderController.class.
                                        getClassLoader()
                                        .getResourceAsStream("mock/GetProduct.json"), Charset.defaultCharset()
                        ))));
    }
    private OrderRequest getMockOrderRequest() {
        return OrderRequest.builder()
                .productId(1)
                .paymentMode(PaymentMode.DEPOSIT)
                .quantity(10)
                .totalAmount(200)
                .build();
    }


    @Test
    public void test_WhenPlaceOrder_DoPayment_Success() throws Exception {
        // First Place Order
        // Get Order by OrderId from DB
        // Check Output

        OrderRequest orderRequest = getMockOrderRequest();
        MvcResult mvcResult =
                mockMvc.perform(MockMvcRequestBuilders.post("/order/placeOrder")
                            .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("Customer")))
                            .contentType(MediaType.APPLICATION_JSON_VALUE)
                            .content(objectMapper.writeValueAsString(orderRequest))
                        ).andExpect(MockMvcResultMatchers.status().isOk())
                        .andReturn();

        String orderId = mvcResult.getResponse().getContentAsString();
        Optional<Order> order = orderRepository.findById(Long.valueOf(orderId));

        Order dbOrder = order.get();
        assertTrue(order.isPresent());
        assertEquals(Long.parseLong(orderId),dbOrder.getOrderId());
        assertEquals("PLACED",dbOrder.getOrderStatus());
        assertEquals(orderRequest.getTotalAmount(),dbOrder.getAmount());
        assertEquals(orderRequest.getQuantity(),dbOrder.getQuantity());
    }

    @Test
    void test_WhenPlaceOrderWithWrongAccess_thenThrows403() throws Exception {
        OrderRequest orderRequest = getMockOrderRequest();
        MvcResult mvcResult =
                mockMvc.perform(MockMvcRequestBuilders.post("/order/placeOrder")
                                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("Admin")))
                                .contentType(MediaType.APPLICATION_JSON_VALUE)
                                .content(objectMapper.writeValueAsString(orderRequest))
                        ).andExpect(MockMvcResultMatchers.status().isForbidden())
                        .andReturn();
    }

    @Test
    void test_WhenGetOrder_Success() throws Exception {
        MvcResult mvcResult =
                mockMvc.perform(MockMvcRequestBuilders.post("/order/1")
                        .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("Admin")))
                        .contentType(MediaType.APPLICATION_JSON_VALUE))
                        .andExpect(MockMvcResultMatchers.status().isOk())
                        .andReturn();
        String actualResponse = mvcResult.getResponse().getContentAsString();
        Order order = orderRepository.findById(1l).get();
        String expectedResponse = getOrderResponse(order);

        Assertions.assertEquals(actualResponse,expectedResponse);

    }


    @Test
    void testWhen_GetOrder_Order_Not_Found() throws Exception {
        MvcResult mvcResult =
                mockMvc.perform(MockMvcRequestBuilders.post("/order/3")
                                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("Admin")))
                                .contentType(MediaType.APPLICATION_JSON_VALUE))
                        .andExpect(MockMvcResultMatchers.status().isNotFound())
                        .andReturn();

    }

    private String getOrderResponse(Order order) throws IOException {

        OrderResponse.PaymentDetails paymentDetails =
                objectMapper.readValue(
                        StreamUtils.copyToString(OrderControllerTest.class.
                                getClassLoader().getResourceAsStream("mock/GetPayment.json"),Charset.defaultCharset())
                        ,OrderResponse.PaymentDetails.class
                );

        OrderResponse.ProductDetails productDetails =
                objectMapper.readValue(
                        StreamUtils.copyToString(OrderControllerTest.class.
                                getClassLoader().getResourceAsStream("mock/GetProduct.json"),Charset.defaultCharset())
                        ,OrderResponse.ProductDetails.class
                );
        OrderResponse orderResponse =
                OrderResponse.builder()
                        .paymentDetails(paymentDetails)
                        .productDetails(productDetails)
                        .orderStatus(order.getOrderStatus())
                        .orderDate(order.getOrderDate())
                        .amount(order.getAmount())
                        .orderId(order.getOrderId())
                        .build();

        return objectMapper.writeValueAsString(orderResponse);

    }

}