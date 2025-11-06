-- ===============================
-- ✅ スキーマ初期化スクリプト (schema.sql)
-- ===============================

-- データベースが存在しない場合は作成
CREATE DATABASE IF NOT EXISTS inventory_db
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;

USE inventory_db;

-- -------------------------
-- 1. ユーザーテーブル
-- -------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `user_id` INT AUTO_INCREMENT PRIMARY KEY,
    `user_name` VARCHAR(150) NOT NULL UNIQUE COMMENT 'ログインID。重複不可',
    `user_password` VARCHAR(128) NOT NULL COMMENT 'ハッシュ化済みパスワード'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
COMMENT='アプリケーション利用者情報';

-- -------------------------
-- 2. 商品テーブル
-- -------------------------
DROP TABLE IF EXISTS `product`;
CREATE TABLE `product` (
    `product_id` INT NOT NULL AUTO_INCREMENT COMMENT '商品一意識別子',
    `product_name` VARCHAR(100) NOT NULL COMMENT '商品名（重複不可）',
    `price` INT NOT NULL DEFAULT 0 COMMENT '単価（0以上のみ許可）',
    `description` TEXT COMMENT '商品説明',
    PRIMARY KEY (`product_id`),
    UNIQUE KEY `product_name` (`product_name`),
    CONSTRAINT `product_chk_1` CHECK (`price` >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
COMMENT='商品マスタ';
