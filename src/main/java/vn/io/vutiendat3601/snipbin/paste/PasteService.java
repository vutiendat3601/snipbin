package vn.io.vutiendat3601.snipbin.paste;

import java.time.Instant;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.io.vutiendat3601.snipbin.exception.ConflictException;
import vn.io.vutiendat3601.snipbin.model.request.CreatePasteRequest;
import vn.io.vutiendat3601.snipbin.model.response.CreatePasteResponse;
import vn.io.vutiendat3601.snipbin.pastekey.PasteKeyProvider;

@RequiredArgsConstructor
@Service
public class PasteService {
  private final PasteRepository pasteRepository;
  private final PasteKeyProvider pasteKeyProvider;
  private final PasteBodyStorage pasteBodyStorage;

  @Value("${application.publicServer}")
  private String publicServer;

  @Transactional
  public CreatePasteResponse createPaste(CreatePasteRequest createPasteRequest) {
    // Save paste metadata
    var key =
        createPasteRequest.alias() == null
            ? pasteKeyProvider.getRandomPasteKey()
            : createPasteRequest.alias();
    var now = Instant.now();
    var expiresAt =
        Optional.ofNullable(createPasteRequest.ttlSeconds())
            .map(seconds -> now.plusSeconds(seconds))
            .orElse(null);
    var paste = Paste.builder().key(key).expiresAt(expiresAt).createdAt(now).build();
    var bodyObjectKey = pasteBodyStorage.resolveBodyObjectKey(key, createPasteRequest.ttlSeconds());
    paste.setBodyObjectKey(bodyObjectKey);
    try {
      pasteRepository.insert(paste);
    } catch (DataIntegrityViolationException e) {
      throw new ConflictException(
          "Alias was already taken [alias=%s]".formatted(createPasteRequest.alias()));
    }

    // Save paste body
    pasteBodyStorage.save(bodyObjectKey, createPasteRequest.body());

    var url = publicServer + "/pastes/" + key;
    return new CreatePasteResponse(paste.getKey(), url, paste.getExpiresAt());
  }
}
