package vn.io.vutiendat3601.snipbin.pastekey;

import java.security.SecureRandom;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Component
public class PasteKeyGenerator {
  private final char[] BASE62 =
      "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ".toCharArray();

  private final SecureRandom RNG = new SecureRandom();

  private final PasteKeyFreeRepository pasteKeyFreeRepository;

  @Value("${application.key.length:7}")
  private Integer keyLength;

  @Value("${application.key.batchSize:10000}")
  private Integer keyBatchSize;

  @Transactional
  public List<String> reserveKeys() {
    return pasteKeyFreeRepository.reserveKeys(keyBatchSize);
  }

  @Transactional
  public void refillNewPasteKeys() {
    var maxNumOfKeys = keyBatchSize * 5;
    var randomKeys = new String[maxNumOfKeys];
    for (var i = 0; i < maxNumOfKeys; i++) {
      randomKeys[i] = randomBase62Key();
    }
    pasteKeyFreeRepository.insertKeys(randomKeys);
  }

  private String randomBase62Key() {
    var randomKeyChars = new char[keyLength];
    for (var i = 0; i < keyLength; i++) {
      randomKeyChars[i] = BASE62[RNG.nextInt(62)];
    }
    return new String(randomKeyChars);
  }
}
