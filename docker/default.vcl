vcl 4.1;

backend default {
  .host = "host.docker.internal";
  .port = "8080";

  .connect_timeout = 5s;
  .first_byte_timeout = 30s;
  .between_bytes_timeout = 30s;
}

# PURGE access control
acl purge_acl {
  "0.0.0.0"/0;
  "::"/0;
}

sub vcl_recv {
  # Mapping CDN URL to Spring Boot API
  if (req.url ~ "^/pastes/(.+)$") {
    set req.url = regsub(
      req.url,
      "^/pastes/(.+)$",
      "/v1/pastes/raw/\1"
    );
  }

  # Support cache invalidation
  if (req.method == "PURGE") {
    if (client.ip !~ purge_acl) {
      return (synth(403, "Forbidden"));
    }

    return (purge);
  }

  # Only cache GET and HEAD
  if (req.method != "GET" && req.method != "HEAD") {
    return (pass);
  }

  return (hash);
}

sub vcl_backend_response {
  # Respect origin Cache-Control and Expires.
  # Only apply fallback TTL when neither is present.
  if (
    !beresp.http.Cache-Control &&
    !beresp.http.Expires
  ) {
    if (beresp.status == 404) {
      set beresp.ttl = 1m;
    } else {
      set beresp.ttl = 10m;
    }
  }

  # Retain expired objects for conditional revalidation
  if (beresp.http.ETag || beresp.http.Last-Modified) {
    set beresp.keep = 1h;
  }

  return (deliver);
}

sub vcl_deliver {
  if (obj.hits > 0) {
    set resp.http.X-Cache-Status = "HIT";
  } else {
    set resp.http.X-Cache-Status = "MISS";
  }

  return (deliver);
}

sub vcl_synth {
  if (resp.status == 403) {
    set resp.http.Content-Type = "text/plain";
  }

  return (deliver);
}
