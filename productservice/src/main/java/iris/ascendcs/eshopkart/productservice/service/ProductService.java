package iris.ascendcs.eshopkart.productservice.service;

import iris.ascendcs.eshopkart.productservice.model.ProductRequest;
import iris.ascendcs.eshopkart.productservice.model.ProductResponse;

public interface ProductService {
    long addProduct(ProductRequest productRequest);
    ProductResponse getProductById(long productId);
}
