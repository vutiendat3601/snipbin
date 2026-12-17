package vn.io.vutiendat3601.snipbin.paste;

import java.time.Instant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@RequiredArgsConstructor
@Service
public class PasteSweeper {
  private final PasteRepository pasteRepository;

  @Transactional
  public void sweep() {
    var expiredPastes =
        pasteRepository.findByExpiresAtLessThanOrderByExpiresAtAsc(
            Instant.now(), PageRequest.of(0, 1000));
    var expiredPasteKeys = expiredPastes.stream().map(Paste::getKey).toList();
    pasteRepository.deleteByKeys(expiredPasteKeys);
    log.info(
        "Deleted pastes [numberOfPastes={}, keys={}]", expiredPasteKeys.size(), expiredPasteKeys);
  }
}
