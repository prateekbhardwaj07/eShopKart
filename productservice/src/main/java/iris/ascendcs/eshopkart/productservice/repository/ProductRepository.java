package iris.ascendcs.eshopkart.productservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import iris.ascendcs.eshopkart.productservice.entity.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
	
	@Query(value = "select count(p.productId) = 1 from Product p "
			+ "where p.productId = :productId and p.quantity >= :quantity")
	boolean checkProductInventory(@Param("productId") long productId,
			@Param("quantityId") long quantity);
	
	Product findByProductId(long productId);
	
}
