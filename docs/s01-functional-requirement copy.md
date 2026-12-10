## Functional Requirement
- Create a paste: Submit a text body along with an optional TTL and an optional custom_alias, and receive a short unique key and its shareable URL.
- Read a paste by key: Given a key, return the paste body with low latency, or return 404 Not Found if the key does not exist or has passed its expiration time.
- Expire a paste: Once a paste's TTL elapses, stop serving it to readers and reclaim its metadata row and blob storage.
- Claim a custom alias: Allow a creator to specify an 8-to-32-character custom key on creation, rejecting the request with 409 Conflict if that key is already in use.
- User accounts and authentication, paste editing and versioning, syntax highlighting (handled client-side), full-text search, and detailed analytics beyond basic view counting are out of scope.