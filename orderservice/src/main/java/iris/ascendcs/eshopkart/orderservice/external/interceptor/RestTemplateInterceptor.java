package iris.ascendcs.eshopkart.orderservice.external.interceptor;

import java.io.IOException;

import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class RestTemplateInterceptor implements ClientHttpRequestInterceptor {
	
    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution) throws IOException {
    	Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    	String jwtToken = null;
    	if (authentication != null && authentication.getCredentials() instanceof Object) {
			jwtToken = (String) authentication.getCredentials();
			request.getHeaders().set("Authorization","Bearer "+ jwtToken);
		}
        return execution.execute(request, body);
    }
}
