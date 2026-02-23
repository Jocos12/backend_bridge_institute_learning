-- Run this script if tables are missing (e.g. notifications, login_history, otp_verifications)
-- Execute: mysql -u root -p bridge_institute_learning < schema-mysql.sql

CREATE TABLE IF NOT EXISTS `notifications` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `user_id` bigint NOT NULL,
    `subject` varchar(255) NOT NULL,
    `body` text NOT NULL,
    `type` varchar(50) NOT NULL,
    `sent` bit(1) NOT NULL DEFAULT b'0',
    `sent_at` datetime DEFAULT NULL,
    `created_at` datetime DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_sent` (`sent`),
    CONSTRAINT `fk_notifications_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `login_history` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `user_id` bigint NOT NULL,
    `ip_address` varchar(255) DEFAULT NULL,
    `user_agent` varchar(500) DEFAULT NULL,
    `login_at` datetime DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_login_user` (`user_id`),
    CONSTRAINT `fk_login_history_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `otp_verifications` (
    `id` bigint NOT NULL AUTO_INCREMENT,
    `email` varchar(255) NOT NULL,
    `otp` varchar(6) NOT NULL,
    `expires_at` datetime NOT NULL,
    `used` bit(1) NOT NULL DEFAULT b'0',
    `type` varchar(50) NOT NULL,
    `created_at` datetime DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_otp_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
