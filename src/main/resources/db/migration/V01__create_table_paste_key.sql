CREATE TABLE snipbin.paste_key_free (
  "key" varchar(32) NOT NULL PRIMARY KEY,
  created_at timestamptz(6) NOT NULL DEFAULT current_timestamp
);

CREATE TABLE snipbin.paste_key_used (
  "key" varchar(32) NOT NULL PRIMARY KEY,
  used_at timestamptz(6) NOT NULL DEFAULT current_timestamp
);
