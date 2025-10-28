package iris.ascendcs.eshopkart.orderservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import feign.codec.ErrorDecoder;
import iris.ascendcs.eshopkart.orderservice.external.decoder.CustomErrorDecoder;

@Configuration
public class AppConfig {
    
	@Bean
    ErrorDecoder errorDecoder(){
        return new CustomErrorDecoder();
    }
}
