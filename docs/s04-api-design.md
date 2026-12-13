## API Design

### **1. Create a Paste**
**Endpoint:** `POST /v1/pastes`
#### Request
```text/plain
{
  "body": "Hello world from snipbin application!",
  "ttlSeconds": 86400,
  "alias": "hello-word" | null
}
```

#### Response

**`201 Created` - Paste created successfully**

```text/plain
{
  "key": "abcdefg", | alias
  "url": "https://snipbin.io.vn/abcdefg",
  "expiresAt": "2026-12-10T20:00:00Z"
}
```

**`409 Conflict`** - Alias already taken.

**`413 Payload Too Large`** - Request payload exceeds the allowed size.

### **2. Read a paste metadata**
**Endpoint:** `GET /v1/pastes/{key}`
#### Request

#### Response

**`200 OK` - Get paste successfully**

```json
{
  "key": "abcdefg",
  "alias": "hello-word",
  "url": "https://snipbin.io.vn/abcdefg",
  "expiresAt": "2026-12-10T20:00:00Z"
}
```

**`404 Not Found`** - Missing or expired

### **3. Read raw body of a paste**
**Endpoint:** `GET /raw/{key}`
#### Request

#### Response

**`200 OK` - Get raw body of paste successfully**

```text/plain
Hello world from snipbin application!
```

**`404 Not Found`** - Missing or expired

## **4. Delete a paste**
**Endpoint:** `DELETE /pastes/{key}`
#### Request

#### Response

**`204 No Content` - Deleted the paste successfully**

**`403 Forbidden` - The delete process was not triggered by paste owner**

**`404 Not Found` - The paste not found**