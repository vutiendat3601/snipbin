## Non-functional Requirement
- Key uniqueness: No two live pastes may share the same key. A key collision would overwrite or expose another user's paste.
- Low read latency and high availability: Reads dominate traffic and should return in the low tens of milliseconds. Cached pastes should continue serving from the CDN and in-memory cache even during a brief database outage.
- Durability of live pastes: Once a create call returns 201 Created, the paste's text body must not be lost before its expiration time.
- High cache offload on reads: The read path must serve repeat reads from CDN edges and memory caches so origin database and blob-store load stays small.
- Non-enumerable keys: Keys must not be sequential, preventing a scraper from walking all stored pastes by incrementing an integer.
