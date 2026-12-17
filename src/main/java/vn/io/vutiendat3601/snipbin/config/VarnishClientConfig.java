package vn.io.vutiendat3601.snipbin.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class VarnishClientConfig {
  @Value("${application.cdn.varnishServerUrl}")
  private String varnishServerUrl;

  @Bean
  RestClient varnishClient() {
    return RestClient.builder().baseUrl(varnishServerUrl).build();
  }
}
