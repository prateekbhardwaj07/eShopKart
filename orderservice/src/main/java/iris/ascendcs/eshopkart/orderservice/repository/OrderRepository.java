package iris.ascendcs.eshopkart.orderservice.repository;

import iris.ascendcs.eshopkart.orderservice.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order,Long> {
}
