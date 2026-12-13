package vn.io.vutiendat3601.snipbin.paste;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@RequiredArgsConstructor
@Service
public class PasteBodyStorage {
  private final S3Client s3Client;

  @Value("${application.objectStorage.s3Bucket:vutiendat3601-snipbin}")
  private String s3Bucket;

  public String resolveBodyObjectKey(String pasteKey, Integer ttlSeconds) {
    var objectBodyKey = "paste/" + pasteKey;
    if (ttlSeconds == null) {
      objectBodyKey = "paste/ttl-none/" + pasteKey;
    } else if (ttlSeconds <= 3_600) { // 1 hour
      objectBodyKey = "paste/ttl-1hour/" + pasteKey;
    } else if (ttlSeconds <= 86_400) { // 1 day
      objectBodyKey = "paste/ttl-1day/" + pasteKey;
    } else if (ttlSeconds <= 2_592_000) { // 1 month
      objectBodyKey = "paste/ttl-1month/" + pasteKey;
    } else if (ttlSeconds <= 7_776_000) { // 1 quater
      objectBodyKey = "paste/ttl-1quater/" + pasteKey;
    } else if (ttlSeconds <= 31_104_000) { // 1 year
      objectBodyKey = "paste/ttl-1year/" + pasteKey;
    }
    return objectBodyKey;
  }

  public void save(String objectBodyKey, String body) {
    var putObjectRequest =
        PutObjectRequest.builder()
            .bucket(s3Bucket)
            .key(objectBodyKey)
            .contentType(MediaType.TEXT_PLAIN_VALUE)
            .build();
    s3Client.putObject(putObjectRequest, RequestBody.fromString(body));
  }
}
