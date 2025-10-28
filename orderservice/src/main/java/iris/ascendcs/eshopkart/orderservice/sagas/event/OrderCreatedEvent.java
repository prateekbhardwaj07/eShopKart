package iris.ascendcs.eshopkart.orderservice.sagas.event;

import java.time.Instant;

import iris.ascendcs.ekartshop.commonservice.model.response.PaymentDetail;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderCreatedEvent {
    private long orderId;
    private long productId;
    private long quantity;
    private Instant orderDate;
    private String orderStatus;
    private double amount;
    private PaymentDetail paymentDetail;
}
