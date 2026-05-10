-- data.sql

-- Nettoyage
DELETE FROM bets;
DELETE FROM auctions;
DELETE FROM customers;

-- 1. Création des clients
-- Les mots de passe ci-dessous correspondent à "password123" haché avec BCrypt
INSERT INTO customers (full_name, email, password, budget) VALUES
                                                               ('Alice Manual', 'alice@test.com', '$2a$10$ACgIfvOR2m.Rys0YPmYebeYGt3vjdV7/tOLvll7SaQBbeDDbgtyA2', 500.00),
                                                               ('Bob Auto', 'bob@test.com', '$2a$10$ACgIfvOR2m.Rys0YPmYebeYGt3vjdV7/tOLvll7SaQBbeDDbgtyA2', 2000.00);

-- 2. Création des Enchères (Le reste ne change pas)
INSERT INTO auctions (start_time, end_time, description, current_price, status, version, image_url) VALUES
    (CURRENT_TIMESTAMP() - INTERVAL '1' DAY, CURRENT_TIMESTAMP() + INTERVAL '1' MINUTE , 'Sony PlayStation 5 Pro - 1TB Edition', 50.00, 'OPEN', 0, 'https://images.unsplash.com/photo-1606144042614-b2417e99c4e3?auto=format&fit=crop&w=800&q=80');

INSERT INTO auctions (start_time, end_time, description, current_price, status, version, image_url) VALUES
    (CURRENT_TIMESTAMP() - INTERVAL '2' HOUR, CURRENT_TIMESTAMP() + INTERVAL '2' DAY, 'Canon AE-1 Program - 35mm Film Camera', 120.00, 'OPEN', 0, 'https://images.unsplash.com/photo-1516035069371-29a1b244cc32?auto=format&fit=crop&w=800&q=80');

INSERT INTO auctions (start_time, end_time, description, current_price, status, version, image_url) VALUES
    (CURRENT_TIMESTAMP() - INTERVAL '3' DAY, CURRENT_TIMESTAMP() + INTERVAL '12' HOUR, 'Nike Air Jordan 1 Retro High', 200.00, 'OPEN', 0, 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=800&q=80');

INSERT INTO auctions (start_time, end_time, description, current_price, status, version, image_url) VALUES
    (CURRENT_TIMESTAMP() - INTERVAL '10' DAY, CURRENT_TIMESTAMP() - INTERVAL '1' DAY, 'Rolex Submariner Date', 8500.00, 'CLOSED', 0, 'https://images.unsplash.com/photo-1523275335684-37898b6baf30?auto=format&fit=crop&w=800&q=80');