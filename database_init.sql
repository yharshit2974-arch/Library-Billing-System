-- SQLite Database Script for Library Billing System
-- This script creates the necessary tables for the library management system

-- Books Table
CREATE TABLE IF NOT EXISTS books (
    book_id INTEGER PRIMARY KEY AUTOINCREMENT,
    book_name TEXT NOT NULL,
    author TEXT,
    isbn TEXT
);

-- Members Table
CREATE TABLE IF NOT EXISTS members (
    member_id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    contact TEXT
);

-- Transactions Table (stores all book issue/return transactions and fine calculations)
CREATE TABLE IF NOT EXISTS transactions (
    trans_id INTEGER PRIMARY KEY AUTOINCREMENT,
    member_id INTEGER,
    book_id INTEGER,
    book_name TEXT,
    issue_date TEXT,
    return_date TEXT,
    total_days INTEGER,
    overdue_days INTEGER,
    fine_amount REAL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY(member_id) REFERENCES members(member_id),
    FOREIGN KEY(book_id) REFERENCES books(book_id)
);

-- Sample data
INSERT INTO books (book_name, author, isbn) VALUES 
('Java Programming', 'James Gosling', '978-0-13-110280-7'),
('Database Design', 'C.J. Date', '978-0-13-196741-0'),
('Web Development', 'Jon Duckett', '978-1-119-03548-5');

INSERT INTO members (name, contact) VALUES 
('John Doe', '1234567890'),
('Jane Smith', '0987654321'),
('Mike Johnson', '5555555555');
