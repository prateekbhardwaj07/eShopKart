package iris.ascendcs.eshopkart.productservice.controller;

import brave.sampler.Sampler;
import iris.ascendcs.eshopkart.productservice.model.ProductRequest;
import iris.ascendcs.eshopkart.productservice.model.ProductResponse;
import iris.ascendcs.eshopkart.productservice.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/product")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Bean
    Sampler defaultSampler() {
        return Sampler.ALWAYS_SAMPLE;
    }

    //@PreAuthorize("hasRole('ADMIN')")
    @PostMapping("addProduct")
    public ResponseEntity<Long> addProduct(@RequestBody ProductRequest productRequest) {
        long productId = productService.addProduct(productRequest);
        return new ResponseEntity<>(productId, HttpStatus.CREATED);
    }

    //@PreAuthorize("hasRole('ADMIN') || hasRole('EDITOR')")
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(@PathVariable("id") long productId) {
        ProductResponse productResponse
                = productService.getProductById(productId);
        return new ResponseEntity<>(productResponse, HttpStatus.OK);
    }
}
