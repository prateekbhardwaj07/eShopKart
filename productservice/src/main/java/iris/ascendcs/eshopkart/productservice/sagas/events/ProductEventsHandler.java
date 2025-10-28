package iris.ascendcs.eshopkart.productservice.sagas.events;

import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

import iris.ascendcs.ekartshop.commonservice.sagas.event.ProductBlockedEvent;
import iris.ascendcs.ekartshop.commonservice.sagas.event.UnblockProductEvent;
import iris.ascendcs.eshopkart.productservice.entity.Product;
import iris.ascendcs.eshopkart.productservice.repository.ProductRepository;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class ProductEventsHandler {

	private ProductRepository productRepository;
	
	public ProductEventsHandler(ProductRepository repository) {
		this.productRepository = repository;
	}
	
	@EventHandler
	public void on(ProductBlockedEvent event) {
		Product savedProduct = productRepository.findByProductId(event.getProductId());
		if(savedProduct != null && event.isBlocked()) {
			Product product = Product.builder()
								.productId(event.getProductId())
								.quantity(savedProduct.getQuantity() - event.getQuantity())
								.price(savedProduct.getPrice())
								.productName(savedProduct.getProductName())
								.build();
			product = productRepository.save(product);
			log.info("ProductBlockedEvent handler updated "
					+ "the inventory for product Id : {} with quantity : {}",
					product.getProductId(), product.getQuantity());
		}
	}
	
	@EventHandler
	public void on(UnblockProductEvent event) {
		Product savedProduct = productRepository.findByProductId(event.getProductId());
		if(savedProduct != null && event.isBlocked()) {
			Product product = Product.builder()
								.productId(event.getProductId())
								.quantity(savedProduct.getQuantity() + event.getQuantity())
								.price(savedProduct.getPrice())
								.productName(savedProduct.getProductName())
								.build();
			product = productRepository.save(product);
			log.info("UnblockProductEvent handler updated "
					+ "the inventory for product Id : {} with quantity : {}",
					product.getProductId(), product.getQuantity());
		}
	}
}
