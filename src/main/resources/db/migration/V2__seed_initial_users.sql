INSERT INTO testapp_mesh."user" (id, name, date_of_birth, password)
VALUES (1001, 'Zakir Kuchukov', DATE '1993-05-01', 'password01'),
       (1002, 'Ivan Petrov', DATE '1991-09-14', 'password02')
ON CONFLICT (id) DO NOTHING;

INSERT INTO testapp_mesh.account (id, user_id, balance, initial_balance)
VALUES (2001, 1001, 1000.00, 1000.00),
       (2002, 1002, 500.00, 500.00)
ON CONFLICT (id) DO NOTHING;

INSERT INTO testapp_mesh.email_data (id, user_id, email)
VALUES (3001, 1001, 'zakir.kuchukov@example.com'),
       (3002, 1002, 'ivan.petrov@example.com')
ON CONFLICT (id) DO NOTHING;

INSERT INTO testapp_mesh.phone_data (id, user_id, phone)
VALUES (4001, 1001, '79207865432'),
       (4002, 1002, '79201112233')
ON CONFLICT (id) DO NOTHING;
