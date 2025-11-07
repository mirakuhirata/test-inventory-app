-- ===============================
-- :チェックマーク_緑: スキーマ初期化スクリプト (schema.sql)
-- ===============================
-- データベースが存在しない場合は作成
CREATE DATABASE IF NOT EXISTS inventory_db
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;
USE inventory_db;
-- -------------------------
-- 1. ユーザーテーブル
-- -------------------------
CREATE TABLE `user` (
    user_id INT AUTO_INCREMENT PRIMARY KEY COMMENT 'ユーザー一意識別子',
    user_name VARCHAR(150) NOT NULL UNIQUE COMMENT 'ログインID。重複不可',
    user_password VARCHAR(128) NOT NULL COMMENT 'ハッシュ化済みパスワード'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
COMMENT='アプリケーション利用者情報';
-- -------------------------
-- 2. 商品テーブル
-- -------------------------
CREATE TABLE `product` (
    product_id INT NOT NULL AUTO_INCREMENT COMMENT '商品一意識別子',
    product_name VARCHAR(100) NOT NULL COMMENT '商品名（重複不可）',
    price INT NOT NULL DEFAULT 0 COMMENT '単価（0以上のみ許可）',
    description TEXT COMMENT '商品説明',
    PRIMARY KEY (product_id),
    UNIQUE KEY product_name (product_name),
    CONSTRAINT product_chk_1 CHECK (price >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
COMMENT='商品マスタ';
-- -------------------------
-- 3. 仕入れテーブル
-- -------------------------
CREATE TABLE Purchase (
    purchase_id INT AUTO_INCREMENT PRIMARY KEY COMMENT '仕入れ一意識別子',
    product_id INT NOT NULL COMMENT '商品テーブル参照。削除時CASCADE',
    purchase_quantity INT NOT NULL DEFAULT 1 CHECK (purchase_quantity >= 1) COMMENT '1以上のみ許可',
    purchase_at DATETIME NOT NULL COMMENT '仕入れ日時',
    CONSTRAINT fk_purchase_product FOREIGN KEY (product_id)
        REFERENCES Product (product_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
-- -------------------------
-- 4. 卸しテーブル
-- -------------------------
CREATE TABLE Sale (
    sale_id INT AUTO_INCREMENT PRIMARY KEY COMMENT '卸し一意識別子',
    product_id INT NOT NULL COMMENT '商品テーブル参照。削除時CASCADE',
    sale_quantity INT NOT NULL DEFAULT 1 CHECK (sale_quantity >= 1) COMMENT '1以上のみ許可',
    sale_at DATETIME NOT NULL COMMENT '卸し日時',
    CONSTRAINT fk_sale_product FOREIGN KEY (product_id)
        REFERENCES Product (product_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
-- -------------------------
-- 5. 売上ファイルテーブル
-- -------------------------
CREATE TABLE SalesFile (
    salesFile_id INT AUTO_INCREMENT PRIMARY KEY COMMENT '売上ファイル一意識別子',
    file_name VARCHAR(255) NOT NULL UNIQUE COMMENT 'ファイル名（重複不可）',
    status VARCHAR(50) NOT NULL DEFAULT 'waiting' COMMENT '処理状態(waiting/done等)',
    uploaded_at DATETIME NOT NULL COMMENT 'アップロード日時'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;