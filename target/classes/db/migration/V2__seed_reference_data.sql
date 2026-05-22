INSERT INTO app_user (login, password_hash, full_name, role)
VALUES
    ('admin', '{noop}admin123', 'System Administrator', 'ADMIN'),
    ('accountant', '{noop}admin123', 'Lead Accountant', 'ACCOUNTANT'),
    ('viewer', '{noop}admin123', 'Viewer User', 'VIEWER');

INSERT INTO devices (device_code, merchant_name, location, status)
VALUES
    ('POS-001', 'Asia Mall', 'Bishkek', 'ACTIVE'),
    ('POS-002', 'Dordoi Plaza', 'Bishkek', 'ACTIVE');

INSERT INTO bank_accounts (account_number, account_name, currency, account_type)
VALUES
    ('11800000000000000001', 'Transit KGS', 'KGS', 'TRANSIT'),
    ('11800000000000000002', 'Transit KZT', 'KZT', 'TRANSIT'),
    ('11800000000000000003', 'Transit USD', 'USD', 'TRANSIT'),
    ('11800000000000000004', 'Transit EUR', 'EUR', 'TRANSIT'),
    ('22010000000000000001', 'POS-001 KGS', 'KGS', 'MERCHANT'),
    ('22010000000000000002', 'POS-001 KZT', 'KZT', 'MERCHANT'),
    ('22010000000000000003', 'POS-001 USD', 'USD', 'MERCHANT'),
    ('22010000000000000004', 'POS-001 EUR', 'EUR', 'MERCHANT'),
    ('22010000000000000005', 'POS-002 KGS', 'KGS', 'MERCHANT'),
    ('22010000000000000006', 'POS-002 KZT', 'KZT', 'MERCHANT'),
    ('22010000000000000007', 'POS-002 USD', 'USD', 'MERCHANT'),
    ('22010000000000000008', 'POS-002 EUR', 'EUR', 'MERCHANT');

INSERT INTO device_bank_accounts (device_id, bank_account_id, currency, valid_from)
SELECT d.id, a.id, a.currency, DATE '2024-01-01'
FROM devices d
JOIN bank_accounts a ON
    (d.device_code = 'POS-001' AND a.account_name LIKE 'POS-001 %')
    OR
    (d.device_code = 'POS-002' AND a.account_name LIKE 'POS-002 %');

INSERT INTO currencies (curr_code, rate_date, rate_to_kgs, source)
VALUES
    ('KZT', CURRENT_DATE - INTERVAL '3 day', 0.191000, 'NBKR'),
    ('KZT', CURRENT_DATE - INTERVAL '2 day', 0.192000, 'NBKR'),
    ('KZT', CURRENT_DATE - INTERVAL '1 day', 0.193000, 'NBKR'),
    ('USD', CURRENT_DATE - INTERVAL '3 day', 89.400000, 'NBKR'),
    ('USD', CURRENT_DATE - INTERVAL '2 day', 89.500000, 'NBKR'),
    ('USD', CURRENT_DATE - INTERVAL '1 day', 89.700000, 'NBKR'),
    ('EUR', CURRENT_DATE - INTERVAL '3 day', 97.200000, 'NBKR'),
    ('EUR', CURRENT_DATE - INTERVAL '2 day', 97.500000, 'NBKR'),
    ('EUR', CURRENT_DATE - INTERVAL '1 day', 97.900000, 'NBKR');
