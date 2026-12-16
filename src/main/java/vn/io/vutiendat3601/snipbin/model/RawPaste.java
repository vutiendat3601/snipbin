package vn.io.vutiendat3601.snipbin.model;

import java.time.Instant;

public record RawPaste(String key, String body, Instant expiresAt, long ttlSeconds) {}
