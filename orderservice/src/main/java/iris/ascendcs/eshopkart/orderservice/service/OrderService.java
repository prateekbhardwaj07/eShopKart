package iris.ascendcs.eshopkart.orderservice.service;

import iris.ascendcs.eshopkart.orderservice.model.OrderRequest;
import iris.ascendcs.eshopkart.orderservice.model.OrderResponse;

public interface OrderService {
    long placeOrder(OrderRequest orderRequest);

    OrderResponse getOrderDetails(long orderId);
}
