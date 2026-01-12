-- V1__create_products_table.sql
-- Lesson 3: SQLite database schema for products
--
-- This migration creates the products table for the SQLite lesson.
-- SQLite uses INTEGER PRIMARY KEY AUTOINCREMENT for auto-generated IDs.
--
-- Note: SQLite data types are dynamic (type affinity).
-- Common types: INTEGER, REAL, TEXT, BLOB
-- TIMESTAMP is stored as TEXT (ISO8601 string) or INTEGER (unix timestamp)

CREATE TABLE IF NOT EXISTS products (
    -- INTEGER PRIMARY KEY AUTOINCREMENT creates an auto-incrementing ID
    -- This is SQLite's equivalent of SERIAL or AUTO_INCREMENT in other databases
    id INTEGER PRIMARY KEY AUTOINCREMENT,

    -- TEXT columns for string data
    -- NOT NULL constraint ensures name must be provided
    name VARCHAR(255) NOT NULL,

    -- Nullable description (can be NULL)
    description TEXT,

    -- DECIMAL/NUMERIC in SQLite is stored as TEXT for precision
    -- SQLite doesn't have a native DECIMAL type, but uses TEXT for exact precision
    price DECIMAL(10, 2) NOT NULL,

    -- Category can be NULL
    category VARCHAR(100),

    -- BOOLEAN in SQLite is stored as INTEGER (0 = false, 1 = true)
    -- DEFAULT TRUE sets the default value to 1 (true)
    in_stock BOOLEAN DEFAULT TRUE,

    -- Timestamps stored as TEXT in ISO8601 format
    -- DEFAULT (datetime('now')) sets the current timestamp on insert
    created_at TIMESTAMP DEFAULT (datetime('now')),

    -- Updated timestamp defaults to current time
    updated_at TIMESTAMP DEFAULT (datetime('now'))
);

-- Create an index on category for faster queries
-- Indexes improve query performance for filtered searches
CREATE INDEX IF NOT EXISTS idx_products_category ON products(category);

-- Create an index on in_stock for filtering by availability
CREATE INDEX IF NOT EXISTS idx_products_in_stock ON products(in_stock);

-- Create an index on price for range queries
CREATE INDEX IF NOT EXISTS idx_products_price ON products(price);

-- Insert sample data for testing
-- These rows demonstrate the table structure and provide initial data
INSERT INTO products (name, description, price, category, in_stock) VALUES
    ('Laptop', 'High-performance laptop for gaming and productivity', 999.99, 'Electronics', 1),
    ('Wireless Mouse', 'Ergonomic wireless mouse with precision tracking', 29.99, 'Electronics', 1),
    ('Desk Chair', 'Ergonomic office chair with lumbar support', 249.99, 'Furniture', 0),
    ('Coffee Maker', 'Programmable coffee maker with thermal carafe', 79.99, 'Kitchen', 1),
    ('Headphones', 'Noise-cancelling over-ear headphones', 199.99, 'Electronics', 1);
