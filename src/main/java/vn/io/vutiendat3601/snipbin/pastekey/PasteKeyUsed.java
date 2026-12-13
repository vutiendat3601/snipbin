package vn.io.vutiendat3601.snipbin.pastekey;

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
@Table(name = "paste_key_used", schema = "snipbin")
@Entity
public class PasteKeyUsed {
  @Id private String key;

  private Instant usedAt;
}
