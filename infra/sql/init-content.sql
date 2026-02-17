CREATE DATABASE IF NOT EXISTS content_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE content_db;

CREATE TABLE IF NOT EXISTS content_article (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(512) NOT NULL,
  title_normalized VARCHAR(512) NOT NULL,
  summary VARCHAR(1000) NOT NULL,
  body LONGTEXT NOT NULL,
  body_md5 CHAR(32) NOT NULL,
  body_simhash BIGINT NOT NULL,
  tags VARCHAR(256) DEFAULT NULL,
  topic_dimension VARCHAR(32) NOT NULL,
  topic_key VARCHAR(128) NOT NULL,
  review_score INT DEFAULT 0,
  word_count_excluding_code INT DEFAULT 0,
  index_status VARCHAR(32) DEFAULT 'PENDING',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_content_topic_key_created_at (topic_key, created_at),
  KEY idx_content_title_norm_created_at (title_normalized, created_at),
  KEY idx_content_body_md5_created_at (body_md5, created_at)
);

CREATE TABLE IF NOT EXISTS undo_log (
  id BIGINT NOT NULL AUTO_INCREMENT,
  branch_id BIGINT NOT NULL,
  xid VARCHAR(128) NOT NULL,
  context VARCHAR(128) NOT NULL,
  rollback_info LONGBLOB NOT NULL,
  log_status INT NOT NULL,
  log_created DATETIME NOT NULL,
  log_modified DATETIME NOT NULL,
  ext VARCHAR(100) DEFAULT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY ux_undo_log (xid, branch_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
