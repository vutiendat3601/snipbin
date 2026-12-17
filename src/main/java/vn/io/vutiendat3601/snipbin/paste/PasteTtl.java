package vn.io.vutiendat3601.snipbin.paste;

public enum PasteTtl {
  TTL_1_HOUR(3_600L),
  TTL_1_DAY(86_400L),
  TTL_1_MONTH(2_592_000L),
  TTL_1_QUATER(7_776_000L),
  TTL_1_YEAR(31_104_000L);
  private final long seconds;

  private PasteTtl(long ttlSeconds) {
    this.seconds = ttlSeconds;
  }

  public long getSeconds() {
    return seconds;
  }
}
