package vn.io.vutiendat3601.snipbin.model;

import java.time.Instant;

public record PasteMetadata(String key, Instant expiresAt, String bodyObjectKey) {}
