package vn.io.vutiendat3601.snipbin.config;

import java.net.URI;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

@Configuration
public class S3ClientConfig {
  @Value("${application.objectStorage.s3.url}")
  private String s3Url;

  @Value("${application.objectStorage.s3.accessKeyId}")
  private String s3AccessKeyId;

  @Value("${application.objectStorage.s3.secretAccessKey}")
  private String s3SecretAccessKey;

  @Bean
  S3Client s3Client() {
    return S3Client.builder()
        .endpointOverride(URI.create(s3Url))
        .region(Region.US_EAST_1)
        .credentialsProvider(
            StaticCredentialsProvider.create(
                AwsBasicCredentials.create(s3AccessKeyId, s3SecretAccessKey)))
        .forcePathStyle(true)
        .build();
  }
}
