CREATE TABLE snipbin.paste (
	"key" varchar(32) NOT NULL PRIMARY KEY,
	created_at timestamptz(6) NOT NULL DEFAULT current_timestamp,
	expires_at timestamptz(6) NULL,
	body_object_key varchar(255)
);
