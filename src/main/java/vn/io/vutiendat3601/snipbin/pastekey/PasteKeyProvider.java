package vn.io.vutiendat3601.snipbin.pastekey;

import jakarta.annotation.PostConstruct;
import java.util.concurrent.ConcurrentLinkedQueue;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class PasteKeyProvider {
  private final ConcurrentLinkedQueue<String> pasteKeyQueue = new ConcurrentLinkedQueue<>();
  private final PasteKeyGenerator pasteKeyGenerator;

  @Value("${application.key.refillThreshold:10}")
  private Integer keyRefillThreshold;

  @PostConstruct
  void postConstruct() {
    pasteKeyGenerator.refillNewPasteKeys();
    var keys = pasteKeyGenerator.reserveKeys();
    pasteKeyQueue.addAll(keys);
  }

  public String getRandomPasteKey() {
    if (pasteKeyQueue.size() <= keyRefillThreshold) {
      var keys = pasteKeyGenerator.reserveKeys();
      pasteKeyQueue.addAll(keys);
    }
    return pasteKeyQueue.poll();
  }
}
