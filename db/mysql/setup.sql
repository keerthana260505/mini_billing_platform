
-- It creates two databases: one for real use, one for automatic tests.

CREATE DATABASE IF NOT EXISTS billing;
CREATE DATABASE IF NOT EXISTS billing_test;

-- A throwaway user for tests. It can only touch billing_test, and only from this computer.
-- This password is not a secret: it protects nothing but test data.
CREATE USER IF NOT EXISTS 'billing_test'@'localhost' IDENTIFIED BY 'Test_only_4821';
GRANT ALL PRIVILEGES ON billing_test.* TO 'billing_test'@'localhost';

-- The real user, billing_app, is created by hand so its password is never in a file.
