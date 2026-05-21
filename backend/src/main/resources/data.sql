-- INSERT CATEGORIES
INSERT INTO categories (id, name, type, is_custom) VALUES (1, 'Sueldo', 'INCOME', false);
INSERT INTO categories (id, name, type, is_custom) VALUES (2, 'Honorarios', 'INCOME', false);
INSERT INTO categories (id, name, type, is_custom) VALUES (3, 'Servicios', 'EXPENSE', false);
INSERT INTO categories (id, name, type, is_custom) VALUES (4, 'Alquiler', 'EXPENSE', false);
INSERT INTO categories (id, name, type, is_custom) VALUES (5, 'Comida', 'EXPENSE', false);
INSERT INTO categories (id, name, type, is_custom) VALUES (6, 'Impuestos', 'EXPENSE', false);
INSERT INTO categories (id, name, type, is_custom) VALUES (7, 'Tecnología', 'EXPENSE', true);

-- INSERT CREDIT CARDS
INSERT INTO credit_cards (id, name, closing_day, due_day, credit_limit) VALUES (1, 'Visa Galicia', 20, 3, 1500000.00);
INSERT INTO credit_cards (id, name, closing_day, due_day, credit_limit) VALUES (2, 'Mastercard BBVA', 25, 6, 1000000.00);

-- INSERT DAILY TRANSACTIONS (CASH FLOW DATA FOR LAST 6 MONTHS)
-- December 2025
INSERT INTO transactions (id, description, amount, currency, date, category_id, exchange_rate) VALUES (1, 'Sueldo Diciembre', 800000.00, 'ARS', '2025-12-05', 1, 1.00);
INSERT INTO transactions (id, description, amount, currency, date, category_id, exchange_rate) VALUES (2, 'Servicios Diciembre', 45000.00, 'ARS', '2025-12-10', 3, 1.00);
INSERT INTO transactions (id, description, amount, currency, date, category_id, exchange_rate) VALUES (3, 'Alquiler Diciembre', 250000.00, 'ARS', '2025-12-01', 4, 1.00);
INSERT INTO transactions (id, description, amount, currency, date, category_id, exchange_rate) VALUES (4, 'Consultoría Internacional', 1200.00, 'USD', '2025-12-15', 2, 1420.00);

-- January 2026
INSERT INTO transactions (id, description, amount, currency, date, category_id, exchange_rate) VALUES (5, 'Sueldo Enero', 800000.00, 'ARS', '2026-01-05', 1, 1.00);
INSERT INTO transactions (id, description, amount, currency, date, category_id, exchange_rate) VALUES (6, 'Servicios Enero', 45000.00, 'ARS', '2026-01-10', 3, 1.00);
INSERT INTO transactions (id, description, amount, currency, date, category_id, exchange_rate) VALUES (7, 'Alquiler Enero', 250000.00, 'ARS', '2026-01-01', 4, 1.00);
INSERT INTO transactions (id, description, amount, currency, date, category_id, exchange_rate) VALUES (8, 'Honorarios Enero', 1500.00, 'USD', '2026-01-15', 2, 1430.00);

-- February 2026
INSERT INTO transactions (id, description, amount, currency, date, category_id, exchange_rate) VALUES (9, 'Sueldo Febrero', 850000.00, 'ARS', '2026-02-05', 1, 1.00);
INSERT INTO transactions (id, description, amount, currency, date, category_id, exchange_rate) VALUES (10, 'Servicios Febrero', 48000.00, 'ARS', '2026-02-10', 3, 1.00);
INSERT INTO transactions (id, description, amount, currency, date, category_id, exchange_rate) VALUES (11, 'Alquiler Febrero', 250000.00, 'ARS', '2026-02-01', 4, 1.00);
INSERT INTO transactions (id, description, amount, currency, date, category_id, exchange_rate) VALUES (12, 'Honorarios Febrero', 1500.00, 'USD', '2026-02-15', 2, 1440.00);

-- March 2026
INSERT INTO transactions (id, description, amount, currency, date, category_id, exchange_rate) VALUES (13, 'Sueldo Marzo', 850000.00, 'ARS', '2026-03-05', 1, 1.00);
INSERT INTO transactions (id, description, amount, currency, date, category_id, exchange_rate) VALUES (14, 'Servicios Marzo', 48000.00, 'ARS', '2026-03-10', 3, 1.00);
INSERT INTO transactions (id, description, amount, currency, date, category_id, exchange_rate) VALUES (15, 'Alquiler Marzo', 270000.00, 'ARS', '2026-03-01', 4, 1.00);
INSERT INTO transactions (id, description, amount, currency, date, category_id, exchange_rate) VALUES (16, 'Honorarios Marzo', 1600.00, 'USD', '2026-03-15', 2, 1445.00);

-- April 2026
INSERT INTO transactions (id, description, amount, currency, date, category_id, exchange_rate) VALUES (17, 'Sueldo Abril', 900000.00, 'ARS', '2026-04-05', 1, 1.00);
INSERT INTO transactions (id, description, amount, currency, date, category_id, exchange_rate) VALUES (18, 'Servicios Abril', 52000.00, 'ARS', '2026-04-10', 3, 1.00);
INSERT INTO transactions (id, description, amount, currency, date, category_id, exchange_rate) VALUES (19, 'Alquiler Abril', 270000.00, 'ARS', '2026-04-01', 4, 1.00);
INSERT INTO transactions (id, description, amount, currency, date, category_id, exchange_rate) VALUES (20, 'Honorarios Abril', 1600.00, 'USD', '2026-04-15', 2, 1450.00);

-- May 2026
INSERT INTO transactions (id, description, amount, currency, date, category_id, exchange_rate) VALUES (21, 'Sueldo Mayo', 900000.00, 'ARS', '2026-05-05', 1, 1.00);
INSERT INTO transactions (id, description, amount, currency, date, category_id, exchange_rate) VALUES (22, 'Alquiler Mayo', 270000.00, 'ARS', '2026-05-01', 4, 1.00);
INSERT INTO transactions (id, description, amount, currency, date, category_id, exchange_rate) VALUES (23, 'Compra Supermercado', 75000.00, 'ARS', '2026-05-10', 5, 1.00);
INSERT INTO transactions (id, description, amount, currency, date, category_id, exchange_rate) VALUES (24, 'Cobro Honorarios Mayo', 1800.00, 'USD', '2026-05-15', 2, 1450.00);

-- INSERT CARD TRANSACTIONS (DEFERRED DEBT IN INSTALLMENTS)
INSERT INTO card_transactions (id, description, total_amount, installments, date, credit_card_id, category_id, currency) VALUES (1, 'Notebook Asus', 350000.00, 6, '2026-02-10', 1, 7, 'ARS');
INSERT INTO card_transactions (id, description, total_amount, installments, date, credit_card_id, category_id, currency) VALUES (2, 'Pasajes Bariloche', 800.00, 4, '2026-04-05', 2, 3, 'USD');
INSERT INTO card_transactions (id, description, total_amount, installments, date, credit_card_id, category_id, currency) VALUES (3, 'Supermercado Mensual', 120000.00, 3, '2026-05-12', 1, 5, 'ARS');
INSERT INTO card_transactions (id, description, total_amount, installments, date, credit_card_id, category_id, currency) VALUES (4, 'Celular Samsung', 450000.00, 3, '2026-05-22', 1, 7, 'ARS');

-- INSERT INVESTMENTS
INSERT INTO investments (id, name, type, purchase_date, quantity, purchase_price, current_price, currency) VALUES (1, 'Bono Soberano AL30D', 'BONO', '2026-01-15', 1500.0000, 0.3800, 0.4400, 'USD');
INSERT INTO investments (id, name, type, purchase_date, quantity, purchase_price, current_price, currency) VALUES (2, 'Lecap S31M6', 'LETRA', '2026-02-10', 5000.0000, 1.0200, 1.1500, 'ARS');
INSERT INTO investments (id, name, type, purchase_date, quantity, purchase_price, current_price, currency) VALUES (3, 'FCI Galileo Renta Fija', 'FCI', '2026-03-05', 8000.0000, 120.5000, 138.2000, 'ARS');
INSERT INTO investments (id, name, type, purchase_date, quantity, purchase_price, current_price, currency) VALUES (4, 'Efectivo en Caja de Seguridad', 'EFECTIVO', '2026-05-01', 3500.0000, 1.0000, 1.0000, 'USD');

-- UPDATE SEQUENCES (PostgreSQL) - Para evitar colisiones de IDs automáticas posteriores
SELECT setval('categories_id_seq', (SELECT MAX(id) FROM categories));
SELECT setval('credit_cards_id_seq', (SELECT MAX(id) FROM credit_cards));
SELECT setval('transactions_id_seq', (SELECT MAX(id) FROM transactions));
SELECT setval('card_transactions_id_seq', (SELECT MAX(id) FROM card_transactions));
SELECT setval('investments_id_seq', (SELECT MAX(id) FROM investments));
