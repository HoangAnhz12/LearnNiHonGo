USE nihongo_master;

CREATE TABLE IF NOT EXISTS site_settings (
  id BIGINT PRIMARY KEY,
  site_name VARCHAR(80) NOT NULL,
  tagline VARCHAR(255) NOT NULL,
  announcement VARCHAR(500),
  registration_open BOOLEAN NOT NULL DEFAULT TRUE,
  contact_email VARCHAR(255),
  contact_url VARCHAR(500),
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

INSERT INTO site_settings (
  id, site_name, tagline, announcement, registration_open, contact_email, contact_url
)
SELECT 1, 'Nihongo Master', 'Học tiếng Nhật theo nhịp độ của bạn', NULL, TRUE, NULL, NULL
WHERE NOT EXISTS (SELECT 1 FROM site_settings WHERE id = 1);
