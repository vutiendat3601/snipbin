package vn.io.vutiendat3601.snipbin.paste;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import vn.io.vutiendat3601.snipbin.exception.ConflictException;
import vn.io.vutiendat3601.snipbin.exception.PasteNotFoundException;
import vn.io.vutiendat3601.snipbin.model.RawPaste;
import vn.io.vutiendat3601.snipbin.model.request.CreatePasteRequest;
import vn.io.vutiendat3601.snipbin.model.response.CreatePasteResponse;
import vn.io.vutiendat3601.snipbin.model.response.PasteResponse;
import vn.io.vutiendat3601.snipbin.pastekey.PasteKeyProvider;

@RequiredArgsConstructor
@Service
public class PasteService {
  private final PasteRepository pasteRepository;
  private final PasteKeyProvider pasteKeyProvider;
  private final PasteBodyStorage pasteBodyStorage;
  private final StringRedisTemplate stringRedisTemplate;

  @Qualifier("varnishClient")
  private final RestClient varnishClient;

  @Value("${application.publicServerUrl}")
  private String publicServerUrl;

  @Value("${application.cdnServerUrl}")
  private String cdnServerUrl;

  public PasteResponse getPaste(String key) {
    var paste =
        pasteRepository
            .findById(key)
            .orElseThrow(
                () -> new PasteNotFoundException("Paste not found [key=%s]".formatted(key)));
    var url = getUrl(key);
    var rawUrl = getRawUrl(key);
    return new PasteResponse(key, url, rawUrl, paste.getExpiresAt());
  }

  public RawPaste getRawPaste(String key) {
    var paste =
        pasteRepository
            .findById(key)
            .orElseThrow(
                () -> new PasteNotFoundException("Paste not found [key=%s]".formatted(key)));
    var value = pasteBodyStorage.getValue(paste.getBodyObjectKey());
    var now = Instant.now();
    var ttlSeconds = Duration.between(now, paste.getExpiresAt()).toSeconds();
    if (ttlSeconds <= 0) {
      throw new PasteNotFoundException("Paste not found [key=%s]".formatted(key));
    }

    return new RawPaste(key, value, paste.getExpiresAt(), ttlSeconds);
  }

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

    var url = getUrl(key);
    var rawUrll = getRawUrl(key);
    return new CreatePasteResponse(paste.getKey(), url, rawUrll, paste.getExpiresAt());
  }

  @Transactional
  public void deletePaste(String key) {
    pasteRepository
        .findById(key)
        .orElseThrow(() -> new PasteNotFoundException("Paste not found [key=%s]".formatted(key)));
    pasteRepository.deleteById(key);
    final var METHOD_PURGE = HttpMethod.valueOf("PURGE");
    varnishClient.method(METHOD_PURGE).uri("/pastes/{key}", key).retrieve().toBodilessEntity();
  }

  /* #: Helper */
  private String getUrl(String key) {
    return publicServerUrl + "/pastes/" + key;
  }

  private String getRawUrl(String key) {
    return cdnServerUrl + "/pastes/" + key;
  }

  /* # Helper */
}
