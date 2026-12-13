package vn.io.vutiendat3601.snipbin.pastekey;

import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class PasteKeyBloomFilter {
  private final String KEY_ALIAS_BLOOM_FILTER_KEY = "bf:paste:key-alias";
  private final StringRedisTemplate stringRedisTemplate;
  private final PasteKeyUsedRepository pasteKeyUsedRepository;

  public void buildBloomFilter() {
    if (!stringRedisTemplate.hasKey(KEY_ALIAS_BLOOM_FILTER_KEY)) {
      pasteKeyUsedRepository.findAll();
    }
  }

  public Boolean mightContain(String alias) {
    return stringRedisTemplate.execute(
        (RedisCallback<Boolean>)
            connection -> {
              var result =
                  (Number)
                      connection.execute(
                          "BF.EXISTS",
                          KEY_ALIAS_BLOOM_FILTER_KEY.getBytes(StandardCharsets.UTF_8),
                          alias.getBytes(StandardCharsets.UTF_8));

              return result.longValue() == 1;
            });
  }

  public Boolean add(String key) {
    return stringRedisTemplate.execute(
        (RedisCallback<Boolean>)
            connection -> {
              var result =
                  (Number)
                      connection.execute(
                          "BF.ADD",
                          KEY_ALIAS_BLOOM_FILTER_KEY.getBytes(StandardCharsets.UTF_8),
                          key.getBytes(StandardCharsets.UTF_8));
              return result.longValue() == 1;
            });
  }
}
