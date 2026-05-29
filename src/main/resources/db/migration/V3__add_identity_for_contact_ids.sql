CREATE SEQUENCE IF NOT EXISTS testapp_mesh.email_data_id_seq;
CREATE SEQUENCE IF NOT EXISTS testapp_mesh.phone_data_id_seq;

ALTER TABLE testapp_mesh.email_data
    ALTER COLUMN id SET DEFAULT nextval('testapp_mesh.email_data_id_seq');

ALTER TABLE testapp_mesh.phone_data
    ALTER COLUMN id SET DEFAULT nextval('testapp_mesh.phone_data_id_seq');

SELECT setval('testapp_mesh.email_data_id_seq',
              GREATEST((SELECT COALESCE(MAX(id), 0) FROM testapp_mesh.email_data), 1),
              true);

SELECT setval('testapp_mesh.phone_data_id_seq',
              GREATEST((SELECT COALESCE(MAX(id), 0) FROM testapp_mesh.phone_data), 1),
              true);
