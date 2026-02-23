-- Run this in MySQL to set up the database
-- (Spring Boot will auto-create the table, but run this first to create the DB)

CREATE DATABASE IF NOT EXISTS urlshortener;
USE urlshortener;

-- Spring Boot auto-creates this table via JPA, but here it is for reference:
CREATE TABLE IF NOT EXISTS urls (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    original_url VARCHAR(2048) NOT NULL,
    short_code VARCHAR(50) NOT NULL UNIQUE,
    click_count BIGINT DEFAULT 0,
    created_at DATETIME NOT NULL,
    INDEX idx_short_code (short_code)
);
