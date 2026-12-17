package vn.io.vutiendat3601.snipbin.redis;

import java.time.Duration;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@RequiredArgsConstructor
@Service
public class RedisService {
  private final StringRedisTemplate redisTemplate;
  private final ObjectMapper objectMapper;

  public <T> void set(String key, T value, long durationSeconds) {
    try {
      var json = objectMapper.writeValueAsString(value);
      redisTemplate.opsForValue().set(key, json, Duration.ofSeconds(durationSeconds));
      log.info("Set cache [key={}].", key);
    } catch (JacksonException e) {
      log.error("Caught JacksonException.", e);
      throw new IllegalStateException("Failed to serialize Redis value for key: " + key, e);
    }
  }

  public <T> T get(String key, Class<T> type) {
    var json = redisTemplate.opsForValue().get(key);

    if (json == null) {
      log.info("Cache missed [key={}].", key);
      return null;
    }
    log.info("Cache hit [key={}].", key);

    try {
      return objectMapper.readValue(json, type);
    } catch (JacksonException e) {
      log.error("Caught JacksonException.", e);
      throw new IllegalStateException("Failed to deserialize Redis value for key: " + key, e);
    }
  }
}
