package vn.io.vutiendat3601.snipbin.paste;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.awscore.exception.AwsServiceException;
import software.amazon.awssdk.core.exception.SdkClientException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.InvalidObjectStateException;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;

@Slf4j
@RequiredArgsConstructor
@Service
public class PasteBodyStorage {
  private final S3Client s3Client;

  @Value("${application.objectStorage.s3Bucket:vutiendat3601-snipbin}")
  private String s3Bucket;

  public String resolveBodyObjectKey(String pasteKey, Integer ttlSeconds) {
    var bodyObjectKey = "paste/" + pasteKey;
    if (ttlSeconds == null) {
      bodyObjectKey = "paste/ttl-none/" + pasteKey;
    } else if (ttlSeconds <= PasteTtl.TTL_1_HOUR.getSeconds()) {
      bodyObjectKey = "paste/ttl-1hour/" + pasteKey;
    } else if (ttlSeconds <= PasteTtl.TTL_1_DAY.getSeconds()) {
      bodyObjectKey = "paste/ttl-1day/" + pasteKey;
    } else if (ttlSeconds <= PasteTtl.TTL_1_MONTH.getSeconds()) {
      bodyObjectKey = "paste/ttl-1month/" + pasteKey;
    } else if (ttlSeconds <= PasteTtl.TTL_1_QUATER.getSeconds()) {
      bodyObjectKey = "paste/ttl-1quater/" + pasteKey;
    } else if (ttlSeconds <= PasteTtl.TTL_1_YEAR.getSeconds()) {
      bodyObjectKey = "paste/ttl-1year/" + pasteKey;
    }
    log.debug("Resolved body object key [bodyObjectKey={}]", bodyObjectKey);
    return bodyObjectKey;
  }

  public void save(String bodyObjectKey, String body) {
    var putObjectRequest =
        PutObjectRequest.builder()
            .bucket(s3Bucket)
            .key(bodyObjectKey)
            .contentType(MediaType.TEXT_PLAIN_VALUE)
            .build();
    s3Client.putObject(putObjectRequest, RequestBody.fromString(body));
  }

  public String getValue(String bodyObjectKey) {
    var getObjectRequest = GetObjectRequest.builder().bucket(s3Bucket).key(bodyObjectKey).build();
    var value = (String) null;
    try (var responseInputStream = s3Client.getObject(getObjectRequest)) {
      value = new String(responseInputStream.readAllBytes(), StandardCharsets.UTF_8);
    } catch (NoSuchKeyException e) {
      log.error("Error happened when get Paste value from object storage.", e);
    } catch (InvalidObjectStateException e) {
      log.error("Error happened when get Paste value from object storage.", e);
    } catch (S3Exception e) {
      log.error("Error happened when get Paste value from object storage.", e);
    } catch (AwsServiceException e) {
      log.error("Error happened when get Paste value from object storage.", e);
    } catch (SdkClientException e) {
      log.error("Error happened when get Paste value from object storage.", e);
    } catch (IOException e) {
      log.error("Error happened when get Paste value from object storage.", e);
    }
    return value;
  }
}
