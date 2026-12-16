package vn.io.vutiendat3601.snipbin.model.response;

import java.time.Instant;

public record CreatePasteResponse(String key, String url, String rawUrl, Instant expiresAt) {}
