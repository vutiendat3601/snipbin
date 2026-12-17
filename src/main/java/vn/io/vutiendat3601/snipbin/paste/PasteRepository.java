package vn.io.vutiendat3601.snipbin.paste;

import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PasteRepository extends JpaRepository<Paste, String> {
  @Modifying
  @Query(
      value =
          """
          INSERT INTO snipbin.paste ("key", created_at, expires_at, body_object_key)
          VALUES(:#{#paste.key}, current_timestamp, :#{#paste.expiresAt}, :#{#paste.bodyObjectKey})
          """,
      nativeQuery = true)
  int insert(@Param("paste") Paste paste);

  List<Paste> findByExpiresAtLessThanOrderByExpiresAtAsc(Instant timestamp, Pageable pageable);

  @Modifying
  @Query(
      value =
          """
          DELETE FROM snipbin.paste WHERE "key" IN :keys
          """,
      nativeQuery = true)
  void deleteByKeys(Iterable<String> keys);
}
