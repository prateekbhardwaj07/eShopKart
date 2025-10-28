package iris.ascendcs.eshopkart.cloudgateway.util;

import java.time.Duration;

import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Service;

import iris.ascendcs.eshopkart.cloudgateway.external.model.EKartUserDetails;
import reactor.core.publisher.Mono;

@Service
public class CacheService {

//	@Autowired
//	private RedisTemplate<String, String> redisTemplate;
	
	private final ReactiveRedisTemplate<String, String> reactorRedisTemplate;

    public CacheService(ReactiveRedisTemplate<String, String> redisTemplate) {
		this.reactorRedisTemplate = redisTemplate;
    }
       
	
	public Mono<Boolean> isTokenAvailable(String token) {
		Mono<Boolean> expiryMono = reactorRedisTemplate.getExpire(token).flatMap(result -> {
			return Mono.just(result.compareTo(Duration.ZERO) > 0);
		});
		return reactorRedisTemplate.hasKey(token)
				.zipWith(expiryMono, Boolean::logicalAnd);
	}
	
	public Mono<EKartUserDetails> getUserDetailsFromCache(String token) {
		Mono<String> detailsDelim = reactorRedisTemplate.opsForValue().get(token);
		EKartUserDetails userDetails = new EKartUserDetails();
		return detailsDelim.flatMap(delim -> Mono.just(userDetails.getUserDetailsObject(delim)));
		
	}
	
	public Mono<Boolean> saveUserDetailsInCache(String token, String userDetails) {
		Mono<Boolean> saveMono = reactorRedisTemplate.opsForValue().set(token, userDetails);
		Mono<Boolean> expiryMono = reactorRedisTemplate.expire(token, Duration.ofMinutes(30l)); // expire in 30 minutes
		return saveMono.zipWith(expiryMono, Boolean::logicalAnd);
	}
	
	public Mono<Long> deleteTokenKey(String token) {
		return reactorRedisTemplate.delete(token);
	};
	
}
