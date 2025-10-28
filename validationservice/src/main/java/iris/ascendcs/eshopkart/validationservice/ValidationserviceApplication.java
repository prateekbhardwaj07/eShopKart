package iris.ascendcs.eshopkart.validationservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {
		"iris.ascendcs.ekartshop.commonservice",
		"iris.ascendcs.ekartshop.validationservice"
})
public class ValidationserviceApplication {

	public static void main(String[] args) {
		SpringApplication.run(ValidationserviceApplication.class, args);
	}

}
