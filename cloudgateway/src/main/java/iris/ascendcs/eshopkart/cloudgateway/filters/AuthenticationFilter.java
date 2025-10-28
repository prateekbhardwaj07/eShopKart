package iris.ascendcs.eshopkart.cloudgateway.filters;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.ServerWebExchange;
import iris.ascendcs.eshopkart.cloudgateway.CloudgatewayApplication;
import iris.ascendcs.eshopkart.cloudgateway.config.RouteValidator;
import iris.ascendcs.eshopkart.cloudgateway.external.model.EKartUserDetails;
import iris.ascendcs.eshopkart.cloudgateway.external.model.EKartUserDetails.EKartUserDetailsBuilder;
import iris.ascendcs.eshopkart.cloudgateway.external.response.UserDetailsResponse;
import iris.ascendcs.eshopkart.cloudgateway.util.CacheService;
import iris.ascendcs.eshopkart.cloudgateway.util.JwtService;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Component
@RefreshScope
@Slf4j
public class AuthenticationFilter extends AbstractGatewayFilterFactory<AuthenticationFilter.Config> {

    @Autowired
    private final CacheService cacheService;
	
    @Autowired
	private RouteValidator validator;
	
    @Autowired
	private JwtService jwtService;
	
    @Autowired
	private WebClient webClient;

    
	public static class Config {
	}

	public AuthenticationFilter(CacheService cacheService) {
		super(Config.class);
		this.cacheService = cacheService;
	}

	@Override
	public GatewayFilter apply(Config config) {
		return (exchange, chain) -> {
		    if (validator.isSecured.test(exchange.getRequest())) {
		        // Check for Authorization header
		        String authHeader = exchange.getRequest().getHeaders().getFirst("Authentication");
		        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
		            return this.onError(exchange, HttpStatus.BAD_REQUEST, "No or invalid Authorization header");
		        }

		        final String jwtToken = authHeader.substring(7);

		        if (!jwtService.validateToken(jwtToken)) {
		            return this.onError(exchange, HttpStatus.UNAUTHORIZED, "Invalid Auth Token, Kindly Register In System");
		        }

		        // Reactive chain: return it so it executes
		        return findUserDetailsNew(jwtToken)
		                .doOnNext(details -> log.info("User details retrieval successful for token: {}", jwtToken))
		                .flatMap(result -> {
		                    EKartUserDetails ekartUserDetails = (EKartUserDetails) result;
		                    ServerWebExchange modifiedExchange = exchange.mutate()
		                            .request(exchange.getRequest().mutate()
		                                    .header("loggedInUser", ekartUserDetails.getUsername())
		                                    .header("requestToken", jwtToken)
		                                    .build())
		                            .build();
		                    return chain.filter(modifiedExchange);
		                })
		                .onErrorResume(error -> {
		                    log.error("Error during user details retrieval for token {}: {}", jwtToken, error.getMessage());
		                    return this.onError(exchange, HttpStatus.UNAUTHORIZED, "Invalid Auth Token, Kindly Register In System");
		                });
		    }

		    // Non-secured route → continue
		    return chain.filter(exchange);
		};
	}
	
	private Mono<?> findUserDetails(String jwtToken){
		Mono<EKartUserDetails> ekartUserDetailsMono = cacheService.getUserDetailsFromCache(jwtToken);
		return cacheService.isTokenAvailable(jwtToken)
				.doOnNext(result -> log.error("Token availability in cache: " + result))
				.flatMap(isAvailable -> {
					if(isAvailable) {
						return 	ekartUserDetailsMono
									.doOnNext(details -> System.out.println("User details fetched from cache for token: " + jwtToken))
									.flatMap(ekartUserDetails -> {
										if(ekartUserDetails != null && ekartUserDetails.getUsername() != null) {
											return Mono.just(ekartUserDetails);
										}
										return cacheService.deleteTokenKey(jwtToken)
												.then(Mono.error(new RuntimeException("userdetails not found in cache, deleted token key")));
						});
					}
					else {
						return Mono.just(jwtService.getUsernameFromToken(jwtToken))
								.doOnNext(username -> log.error("Username extracted from token: " + username))
								.flatMap(username -> {
									return getUsersDetailsForToken(username)
											.doOnNext(details -> log.error("User details fetched from identity service for username: " + username))
											.flatMap(ekartUserDetails -> {
												if(ekartUserDetails != null && ekartUserDetails.getUsername() != null) {
													return cacheService.saveUserDetailsInCache(jwtToken, ekartUserDetails.toString())
															.then(Mono.just(ekartUserDetails));
												}
												return Mono.error(new RuntimeException("identity service returned null after token was not found in cache"));
											});
								});
					}
				})
				.onErrorResume(error -> {
					return Mono.error(new RuntimeException("Error while fetching user details: " + error.getMessage()));
				})
				.log("findUserDetails");
	}
	
	public Mono<?> findUserDetailsNew(String jwtToken){
		Mono<EKartUserDetails> ekartUserDetailsMono = cacheService.getUserDetailsFromCache(jwtToken);
		return cacheService.isTokenAvailable(jwtToken)
		        .doOnNext(result -> log.debug("Token availability in cache: {}", result))
		        .flatMap(isAvailable -> {
		            if (isAvailable) {
		                return ekartUserDetailsMono
		                        .doOnNext(details -> log.info("User details fetched from cache for token: {}", jwtToken))
		                        .flatMap(details -> {
		                            if (details != null && details.getUsername() != null) {
		                                return Mono.just(details);
		                            }
		                            return cacheService.deleteTokenKey(jwtToken)
		                                    .then(Mono.error(new RuntimeException("User details not found in cache, deleted token key")));
		                        });
		            } else {
		                return Mono.fromCallable(() -> jwtService.getUsernameFromToken(jwtToken))
		                        .doOnNext(username -> log.debug("Username extracted from token: {}", username))
		                        .flatMap(username -> getUsersDetailsForToken(username)
		                                .doOnNext(details -> log.info("User details fetched from identity service for username: {}", username))
		                                .flatMap(details -> {
		                                    if (details != null && details.getUsername() != null) {
		                                        return cacheService.saveUserDetailsInCache(jwtToken, details.toString())
		                                                .thenReturn(details);
		                                    }
		                                    return Mono.error(new RuntimeException("Identity service returned null after token was not found in cache"));
		                                }));
		            }
		        })
		        .onErrorMap(error -> new RuntimeException("Error while fetching user details", error));
	}
	
	
	private Mono<EKartUserDetails> getUsersDetailsForToken(String username) {
		return webClient.get()
					.uri(uribuilder -> uribuilder.path("/authentication").path("/get-details").queryParam("username", username).build())
					.retrieve()
					.bodyToMono(UserDetailsResponse.class)
					.doOnSuccess(response -> log.error("Response received from identity service for username " + username))
					.map(result -> {
							return EKartUserDetailsBuilder.builder().with($ -> {
									$.username(result.getUsername());
									$.password(result.getPassword());
									$.authorities(result.getUserRoles());
							}).build();
					})
					.doOnError(error -> {
						Mono.just("Error occured while consuming (get-details) endpoint" + error.getMessage());
					});		
	}

	private Mono<Void> onError(ServerWebExchange exchange, HttpStatus httpStatus, String errorMsg) {
		ServerHttpResponse response = exchange.getResponse();
		response.setStatusCode(httpStatus);
		response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

		String errorJson = "{\"error\": \"" + errorMsg + "\"}";
		DataBuffer buffer = response.bufferFactory().wrap(errorJson.getBytes(StandardCharsets.UTF_8));

		return response.writeWith(Mono.just(buffer));
	}
	
	private Mono<ServerResponse> sendError(ServerWebExchange exchange, HttpStatus httpStatus, String errorMsg) {
		return ServerResponse.status(httpStatus)
				.contentType(MediaType.APPLICATION_JSON)
				.body(BodyInserters.fromValue("{\"error\": \"" + errorMsg + "\"}"));
	}
}

//if(cacheService.isTokenAvailable(authToken)) {
//// present in cache
//ekartUserDetails = cacheService.getUserDetailsFromCache(authToken);
//if(ekartUserDetails != null && ekartUserDetails.getUsername() != null) {
//	ServerWebExchange modifiedExchange = exchange.mutate()
//			.request(exchange.getRequest().mutate()
//					.header("loggedInUser", ekartUserDetails.getUsername())
//					.header("requestToken", authToken)
//				.build())
//			.build();
//	return chain.filter(modifiedExchange);
//}
//else {
//	cacheService.deleteTokenKey(authToken);
//	return this.onError(exchange, HttpStatus.UNAUTHORIZED, "Invalid Auth Token, Kindly Register In System");
//}
//} else {
//// not present in cache
//String username = jwtService.getUsernameFromToken(authToken);
//ekartUserDetails = getUsersDetailsForToken(username);
//if (ekartUserDetails != null && ekartUserDetails.getUsername() != null) {
//	cacheService.saveUserDetailsInCache(authToken, ekartUserDetails.toString());
//	ServerWebExchange modifiedExchange = exchange.mutate()
//			.request(exchange.getRequest().mutate()
//					.header("loggedInUser", ekartUserDetails.getUsername())
//					.header("requestToken", authToken)
//					.build())
//			.build();
//	return chain.filter(modifiedExchange);
//}
//else {
//	// user details not found for token
//	// delete from redis_cache and ask user to register
//	cacheService.deleteTokenKey(authToken);
//	return this.onError(exchange, HttpStatus.UNAUTHORIZED, "Invalid Auth Token, Kindly Register In System");
//}
//}
//} else {
//// invalid token
//cacheService.deleteTokenKey(authToken);
//return this.onError(exchange, HttpStatus.BAD_REQUEST, "Invalid Auth Token, Kindly generate again");
//}
//} else {
//return this.onError(exchange, HttpStatus.BAD_REQUEST, "Authentication Header Missing");
//}
//}
//return chain.filter(exchange);
//});
//}
//