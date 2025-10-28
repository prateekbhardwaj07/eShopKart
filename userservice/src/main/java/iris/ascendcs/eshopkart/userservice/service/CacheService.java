package iris.ascendcs.eshopkart.userservice.service;

import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class CacheService {

	@Autowired
	private RedisTemplate<String, String> redisTemplate;
	
	public void saveUserInCache(String token, String detailsDelimText, long expirytimeInMills) {
		redisTemplate.opsForValue().set(token, detailsDelimText, expirytimeInMills, TimeUnit.MILLISECONDS);
	}
	
	
	
}
