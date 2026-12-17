package vn.io.vutiendat3601.snipbin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class SnipbinApplication {
  public static void main(String[] args) {
    SpringApplication.run(SnipbinApplication.class, args);
  }
}
