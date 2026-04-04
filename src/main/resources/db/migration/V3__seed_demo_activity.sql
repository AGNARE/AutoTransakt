INSERT INTO app_user (login, password_hash, full_name, role)
VALUES
    ('admin2', '{noop}admin123', 'Operations Admin', 'ADMIN'),
    ('accountant2', '{noop}admin123', 'Shift Accountant', 'ACCOUNTANT')
ON CONFLICT (login) DO NOTHING;

INSERT INTO devices (device_code, merchant_name, location, status)
VALUES
    ('POS-003', 'Bishkek Park', 'Bishkek', 'ACTIVE')
ON CONFLICT (device_code) DO NOTHING;

INSERT INTO bank_accounts (account_number, account_name, currency, account_type)
VALUES
    ('22010000000000000009', 'POS-003 KGS', 'KGS', 'MERCHANT'),
    ('22010000000000000010', 'POS-003 KZT', 'KZT', 'MERCHANT'),
    ('22010000000000000011', 'POS-003 USD', 'USD', 'MERCHANT'),
    ('22010000000000000012', 'POS-003 EUR', 'EUR', 'MERCHANT')
ON CONFLICT (account_number) DO NOTHING;

INSERT INTO device_bank_accounts (device_id, bank_account_id, currency, valid_from)
SELECT d.id, a.id, a.currency, DATE '2024-01-01'
FROM devices d
JOIN bank_accounts a ON d.device_code = 'POS-003' AND a.account_name LIKE 'POS-003 %'
WHERE NOT EXISTS (
    SELECT 1
    FROM device_bank_accounts m
    WHERE m.device_id = d.id
      AND m.bank_account_id = a.id
      AND m.valid_from = DATE '2024-01-01'
);

INSERT INTO currencies (curr_code, rate_date, rate_to_kgs, source)
VALUES
    ('KZT', CURRENT_DATE, 0.194000, 'NBKR'),
    ('USD', CURRENT_DATE, 89.900000, 'NBKR'),
    ('EUR', CURRENT_DATE, 98.400000, 'NBKR'),
    ('KZT', CURRENT_DATE - INTERVAL '7 day', 0.190000, 'NBKR'),
    ('USD', CURRENT_DATE - INTERVAL '7 day', 89.200000, 'NBKR'),
    ('EUR', CURRENT_DATE - INTERVAL '7 day', 97.100000, 'NBKR')
ON CONFLICT (curr_code, rate_date) DO NOTHING;

INSERT INTO registries (mpc_registry_id, registry_date, received_at, total_records, status, processed_at, error_details)
VALUES
    ('MPC-DEMO-001', CURRENT_DATE - INTERVAL '2 day', ((CURRENT_DATE - INTERVAL '2 day')::date + TIME '18:05') AT TIME ZONE 'Asia/Bishkek', 3, 'DONE', ((CURRENT_DATE - INTERVAL '2 day')::date + TIME '18:12') AT TIME ZONE 'Asia/Bishkek', NULL),
    ('MPC-DEMO-002', CURRENT_DATE, (CURRENT_DATE + TIME '15:20') AT TIME ZONE 'Asia/Bishkek', 4, 'DONE', (CURRENT_DATE + TIME '15:28') AT TIME ZONE 'Asia/Bishkek', NULL)
ON CONFLICT (mpc_registry_id) DO NOTHING;

INSERT INTO transactions (id, registry_id, device_code, oper_date_time, curr, amnt, amnt_kgs, card_number_masked, external_transaction_id, status, error_code, error_details, created_at)
SELECT gen_random_uuid(), r.id, 'POS-001',
       ((CURRENT_DATE - INTERVAL '2 day')::date + TIME '10:15') AT TIME ZONE 'Asia/Bishkek',
       'KGS', 2500.00, 2500.00, '440563******7890', 'TX-DEMO-1001', 'COMPLETED', NULL, NULL,
       ((CURRENT_DATE - INTERVAL '2 day')::date + TIME '18:06') AT TIME ZONE 'Asia/Bishkek'
FROM registries r
WHERE r.mpc_registry_id = 'MPC-DEMO-001'
  AND NOT EXISTS (SELECT 1 FROM transactions t WHERE t.external_transaction_id = 'TX-DEMO-1001');

INSERT INTO transactions (id, registry_id, device_code, oper_date_time, curr, amnt, amnt_kgs, card_number_masked, external_transaction_id, status, error_code, error_details, created_at)
SELECT gen_random_uuid(), r.id, 'POS-002',
       ((CURRENT_DATE - INTERVAL '2 day')::date + TIME '12:00') AT TIME ZONE 'Asia/Bishkek',
       'USD', 45.20, 4063.48, '440563******3210', 'TX-DEMO-1002', 'COMPLETED', NULL, NULL,
       ((CURRENT_DATE - INTERVAL '2 day')::date + TIME '18:06') AT TIME ZONE 'Asia/Bishkek'
FROM registries r
WHERE r.mpc_registry_id = 'MPC-DEMO-001'
  AND NOT EXISTS (SELECT 1 FROM transactions t WHERE t.external_transaction_id = 'TX-DEMO-1002');

INSERT INTO transactions (id, registry_id, device_code, oper_date_time, curr, amnt, amnt_kgs, card_number_masked, external_transaction_id, status, error_code, error_details, created_at)
SELECT gen_random_uuid(), r.id, 'POS-003',
       ((CURRENT_DATE - INTERVAL '2 day')::date + TIME '14:30') AT TIME ZONE 'Asia/Bishkek',
       'EUR', 28.75, 2804.00, '516936******8888', 'TX-DEMO-1003', 'COMPLETED', NULL, NULL,
       ((CURRENT_DATE - INTERVAL '2 day')::date + TIME '18:07') AT TIME ZONE 'Asia/Bishkek'
FROM registries r
WHERE r.mpc_registry_id = 'MPC-DEMO-001'
  AND NOT EXISTS (SELECT 1 FROM transactions t WHERE t.external_transaction_id = 'TX-DEMO-1003');

INSERT INTO transactions (id, registry_id, device_code, oper_date_time, curr, amnt, amnt_kgs, card_number_masked, external_transaction_id, status, error_code, error_details, created_at)
SELECT gen_random_uuid(), r.id, 'POS-001',
       (CURRENT_DATE + TIME '09:40') AT TIME ZONE 'Asia/Bishkek',
       'KZT', 16000.00, 3104.00, '520312******4444', 'TX-DEMO-2001', 'COMPLETED', NULL, NULL,
       (CURRENT_DATE + TIME '15:21') AT TIME ZONE 'Asia/Bishkek'
FROM registries r
WHERE r.mpc_registry_id = 'MPC-DEMO-002'
  AND NOT EXISTS (SELECT 1 FROM transactions t WHERE t.external_transaction_id = 'TX-DEMO-2001');

INSERT INTO transactions (id, registry_id, device_code, oper_date_time, curr, amnt, amnt_kgs, card_number_masked, external_transaction_id, status, error_code, error_details, created_at)
SELECT gen_random_uuid(), r.id, 'POS-002',
       (CURRENT_DATE + TIME '11:15') AT TIME ZONE 'Asia/Bishkek',
       'KGS', 4800.00, 4800.00, '440563******5555', 'TX-DEMO-2002', 'COMPLETED', NULL, NULL,
       (CURRENT_DATE + TIME '15:22') AT TIME ZONE 'Asia/Bishkek'
FROM registries r
WHERE r.mpc_registry_id = 'MPC-DEMO-002'
  AND NOT EXISTS (SELECT 1 FROM transactions t WHERE t.external_transaction_id = 'TX-DEMO-2002');

INSERT INTO transactions (id, registry_id, device_code, oper_date_time, curr, amnt, amnt_kgs, card_number_masked, external_transaction_id, status, error_code, error_details, created_at)
SELECT gen_random_uuid(), r.id, 'POS-003',
       (CURRENT_DATE + TIME '13:05') AT TIME ZONE 'Asia/Bishkek',
       'USD', 38.50, 3461.15, '516936******6666', 'TX-DEMO-2003', 'COMPLETED', NULL, NULL,
       (CURRENT_DATE + TIME '15:23') AT TIME ZONE 'Asia/Bishkek'
FROM registries r
WHERE r.mpc_registry_id = 'MPC-DEMO-002'
  AND NOT EXISTS (SELECT 1 FROM transactions t WHERE t.external_transaction_id = 'TX-DEMO-2003');

INSERT INTO transactions (id, registry_id, device_code, oper_date_time, curr, amnt, amnt_kgs, card_number_masked, external_transaction_id, status, error_code, error_details, created_at)
SELECT gen_random_uuid(), r.id, 'POS-003',
       (CURRENT_DATE + TIME '14:10') AT TIME ZONE 'Asia/Bishkek',
       'EUR', 24.80, NULL, '520312******7777', 'TX-DEMO-2004', 'FAILED', 'ACCOUNT_CHECK', 'Manual test failure entry',
       (CURRENT_DATE + TIME '15:24') AT TIME ZONE 'Asia/Bishkek'
FROM registries r
WHERE r.mpc_registry_id = 'MPC-DEMO-002'
  AND NOT EXISTS (SELECT 1 FROM transactions t WHERE t.external_transaction_id = 'TX-DEMO-2004');

INSERT INTO postings (id, registry_id, device_code, currency, debit_account_id, credit_account_id, total_amount, total_amount_kgs, tx_count, status, external_reference, created_at, processed_at)
SELECT gen_random_uuid(), r.id, 'POS-001', 'KGS', d.id, c.id, 2500.00, 2500.00, 1, 'SENT', 'DEMO-BP-1001',
       ((CURRENT_DATE - INTERVAL '2 day')::date + TIME '18:09') AT TIME ZONE 'Asia/Bishkek',
       ((CURRENT_DATE - INTERVAL '2 day')::date + TIME '18:10') AT TIME ZONE 'Asia/Bishkek'
FROM registries r
JOIN bank_accounts d ON d.account_number = '11800000000000000001'
JOIN bank_accounts c ON c.account_number = '22010000000000000001'
WHERE r.mpc_registry_id = 'MPC-DEMO-001'
  AND NOT EXISTS (SELECT 1 FROM postings p WHERE p.external_reference = 'DEMO-BP-1001');

INSERT INTO postings (id, registry_id, device_code, currency, debit_account_id, credit_account_id, total_amount, total_amount_kgs, tx_count, status, external_reference, created_at, processed_at)
SELECT gen_random_uuid(), r.id, 'POS-002', 'USD', d.id, c.id, 45.20, 4063.48, 1, 'SENT', 'DEMO-BP-1002',
       ((CURRENT_DATE - INTERVAL '2 day')::date + TIME '18:09') AT TIME ZONE 'Asia/Bishkek',
       ((CURRENT_DATE - INTERVAL '2 day')::date + TIME '18:10') AT TIME ZONE 'Asia/Bishkek'
FROM registries r
JOIN bank_accounts d ON d.account_number = '11800000000000000003'
JOIN bank_accounts c ON c.account_number = '22010000000000000007'
WHERE r.mpc_registry_id = 'MPC-DEMO-001'
  AND NOT EXISTS (SELECT 1 FROM postings p WHERE p.external_reference = 'DEMO-BP-1002');

INSERT INTO postings (id, registry_id, device_code, currency, debit_account_id, credit_account_id, total_amount, total_amount_kgs, tx_count, status, external_reference, created_at, processed_at)
SELECT gen_random_uuid(), r.id, 'POS-003', 'EUR', d.id, c.id, 28.75, 2804.00, 1, 'SENT', 'DEMO-BP-1003',
       ((CURRENT_DATE - INTERVAL '2 day')::date + TIME '18:10') AT TIME ZONE 'Asia/Bishkek',
       ((CURRENT_DATE - INTERVAL '2 day')::date + TIME '18:11') AT TIME ZONE 'Asia/Bishkek'
FROM registries r
JOIN bank_accounts d ON d.account_number = '11800000000000000004'
JOIN bank_accounts c ON c.account_number = '22010000000000000012'
WHERE r.mpc_registry_id = 'MPC-DEMO-001'
  AND NOT EXISTS (SELECT 1 FROM postings p WHERE p.external_reference = 'DEMO-BP-1003');

INSERT INTO postings (id, registry_id, device_code, currency, debit_account_id, credit_account_id, total_amount, total_amount_kgs, tx_count, status, external_reference, created_at, processed_at)
SELECT gen_random_uuid(), r.id, 'POS-001', 'KZT', d.id, c.id, 16000.00, 3104.00, 1, 'SENT', 'DEMO-BP-2001',
       (CURRENT_DATE + TIME '15:25') AT TIME ZONE 'Asia/Bishkek',
       (CURRENT_DATE + TIME '15:26') AT TIME ZONE 'Asia/Bishkek'
FROM registries r
JOIN bank_accounts d ON d.account_number = '11800000000000000002'
JOIN bank_accounts c ON c.account_number = '22010000000000000002'
WHERE r.mpc_registry_id = 'MPC-DEMO-002'
  AND NOT EXISTS (SELECT 1 FROM postings p WHERE p.external_reference = 'DEMO-BP-2001');

INSERT INTO postings (id, registry_id, device_code, currency, debit_account_id, credit_account_id, total_amount, total_amount_kgs, tx_count, status, external_reference, created_at, processed_at)
SELECT gen_random_uuid(), r.id, 'POS-002', 'KGS', d.id, c.id, 4800.00, 4800.00, 1, 'SENT', 'DEMO-BP-2002',
       (CURRENT_DATE + TIME '15:25') AT TIME ZONE 'Asia/Bishkek',
       (CURRENT_DATE + TIME '15:26') AT TIME ZONE 'Asia/Bishkek'
FROM registries r
JOIN bank_accounts d ON d.account_number = '11800000000000000001'
JOIN bank_accounts c ON c.account_number = '22010000000000000005'
WHERE r.mpc_registry_id = 'MPC-DEMO-002'
  AND NOT EXISTS (SELECT 1 FROM postings p WHERE p.external_reference = 'DEMO-BP-2002');

INSERT INTO postings (id, registry_id, device_code, currency, debit_account_id, credit_account_id, total_amount, total_amount_kgs, tx_count, status, external_reference, created_at, processed_at)
SELECT gen_random_uuid(), r.id, 'POS-003', 'USD', d.id, c.id, 38.50, 3461.15, 1, 'SENT', 'DEMO-BP-2003',
       (CURRENT_DATE + TIME '15:26') AT TIME ZONE 'Asia/Bishkek',
       (CURRENT_DATE + TIME '15:27') AT TIME ZONE 'Asia/Bishkek'
FROM registries r
JOIN bank_accounts d ON d.account_number = '11800000000000000003'
JOIN bank_accounts c ON c.account_number = '22010000000000000011'
WHERE r.mpc_registry_id = 'MPC-DEMO-002'
  AND NOT EXISTS (SELECT 1 FROM postings p WHERE p.external_reference = 'DEMO-BP-2003');

INSERT INTO audit_log (event_time, event_type, user_login, entity_type, entity_id, description, ip_address, result)
SELECT (CURRENT_DATE + TIME '15:20') AT TIME ZONE 'Asia/Bishkek', 'LOGIN', 'admin', 'AppUser', 'admin', 'Administrator logged in to demo environment', '127.0.0.1', 'SUCCESS'
WHERE NOT EXISTS (
    SELECT 1 FROM audit_log a
    WHERE a.event_type = 'LOGIN'
      AND a.user_login = 'admin'
      AND a.description = 'Administrator logged in to demo environment'
);

INSERT INTO audit_log (event_time, event_type, user_login, entity_type, entity_id, description, ip_address, result)
SELECT (CURRENT_DATE + TIME '15:21') AT TIME ZONE 'Asia/Bishkek', 'REGISTRY_RECEIVED', 'accountant', 'Registry', 'MPC-DEMO-002', 'Demo registry imported for UI verification', '127.0.0.1', 'SUCCESS'
WHERE NOT EXISTS (
    SELECT 1 FROM audit_log a
    WHERE a.event_type = 'REGISTRY_RECEIVED'
      AND a.entity_id = 'MPC-DEMO-002'
      AND a.description = 'Demo registry imported for UI verification'
);

INSERT INTO audit_log (event_time, event_type, user_login, entity_type, entity_id, description, ip_address, result)
SELECT (CURRENT_DATE + TIME '15:27') AT TIME ZONE 'Asia/Bishkek', 'POSTING_CREATED', 'system', 'Posting', 'DEMO-BP-2003', 'Demo posting created for POS-003/USD', '127.0.0.1', 'SUCCESS'
WHERE NOT EXISTS (
    SELECT 1 FROM audit_log a
    WHERE a.event_type = 'POSTING_CREATED'
      AND a.entity_id = 'DEMO-BP-2003'
      AND a.description = 'Demo posting created for POS-003/USD'
);

INSERT INTO audit_log (event_time, event_type, user_login, entity_type, entity_id, description, ip_address, result)
SELECT (CURRENT_DATE + TIME '15:28') AT TIME ZONE 'Asia/Bishkek', 'ERROR', 'system', 'Transaction', 'TX-DEMO-2004', 'Demo failed transaction for validation of error views', '127.0.0.1', 'WARNING'
WHERE NOT EXISTS (
    SELECT 1 FROM audit_log a
    WHERE a.event_type = 'ERROR'
      AND a.entity_id = 'TX-DEMO-2004'
      AND a.description = 'Demo failed transaction for validation of error views'
);
