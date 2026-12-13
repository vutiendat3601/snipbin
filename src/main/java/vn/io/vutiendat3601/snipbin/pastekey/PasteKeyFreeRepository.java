package vn.io.vutiendat3601.snipbin.pastekey;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PasteKeyFreeRepository extends JpaRepository<PasteKeyFree, String> {
  @Modifying
  @Query(
      value =
          """
          WITH candidate_keys AS (
            SELECT UNNEST(CAST (:keys AS TEXT[])) AS "key"
          ),
          unused_keys AS (
            SELECT ck."key"
            FROM candidate_keys ck
            WHERE NOT EXISTS (
                SELECT 1
                FROM snipbin.paste_key_used pku
                WHERE pku."key" = ck."key"
            )
          )
          INSERT INTO snipbin.paste_key_free (key)
          SELECT "key"
          FROM unused_keys
          ON CONFLICT DO NOTHING
          """,
      nativeQuery = true)
  int insertKeys(@Param("keys") String[] keys);

  @Modifying
  @Query(
      value =
          """
          WITH picked AS (
            SELECT "key"
            FROM snipbin.paste_key_free
            LIMIT :limit
            FOR UPDATE SKIP LOCKED
          ),
          moved AS (
            DELETE FROM snipbin.paste_key_free pkf
            USING picked p
            WHERE pkf."key" = p."key"
            RETURNING pkf."key"
          )
          INSERT INTO snipbin.paste_key_used("key")
          SELECT "key" FROM moved
          RETURNING "key";
          """,
      nativeQuery = true)
  List<String> reserveKeys(@Param("limit") int limit);
}
