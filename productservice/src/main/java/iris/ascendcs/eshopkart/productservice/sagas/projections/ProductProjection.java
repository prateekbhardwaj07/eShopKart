package iris.ascendcs.eshopkart.productservice.sagas.projections;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import iris.ascendcs.ekartshop.commonservice.sagas.model.BlockProduct;
import iris.ascendcs.ekartshop.commonservice.sagas.query.CheckAndBlockProductQuery;
import iris.ascendcs.eshopkart.productservice.entity.Product;
import iris.ascendcs.eshopkart.productservice.repository.ProductRepository;

@Component
public class ProductProjection {

	@Autowired
	private ProductRepository repository;
	
	public BlockProduct getBlockProductDetails(CheckAndBlockProductQuery query)
	{
		BlockProduct product = null;
		boolean availableProduct = 
				repository.checkProductInventory(query.getProductId(), query.getQuantity());
		
		if(availableProduct) {
			Product storedProduct = repository.findByProductId(query.getProductId());
			if(storedProduct != null) {
				product = BlockProduct.builder()
						.orderId(query.getOrderId())
						.productId(storedProduct.getProductId())
						.quantity(query.getQuantity())
						.totalAmount(query.getQuantity() * storedProduct.getPrice())
						.isBlocked(false)
						.build();
			}
		}
		return product;
	}
}
