## Data Model
### **1. Model `paste`**
The paste record is stored in a `relational database`.
```text/plain
key: Key of the paste
key_alias: Custom key alias of the paste
created_at: Timestamp (UTC), the paste was created
expires_at: Timestamp (UTC), the paste will be expired
body_object_key: The object key, which is stored in Object Storage provider
```

### **2. Model `paste_body`**
The paste body is stored in a `object storage provider`.
```text/plain
body_object_key: The object key, which is stored in Object Storage provider
bytes: Content of the paste
```
