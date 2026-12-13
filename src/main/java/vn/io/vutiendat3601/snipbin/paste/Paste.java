package vn.io.vutiendat3601.snipbin.paste;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Table(name = "paste", schema = "snipbin")
@Entity
public class Paste {
  @Id private String key;

  private Instant createdAt;

  private Instant expiresAt;

  private String bodyObjectKey;
}
