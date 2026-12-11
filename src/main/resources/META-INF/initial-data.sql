-- Entering initial departments
INSERT INTO public.departments (id, version, code, name, active, createdat, updatedat) VALUES (1, 1, 'IT-001', 'Information Technology', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO public.departments (id, version, code, name, active, createdat, updatedat) VALUES (2, 1, 'HR-002', 'Human Resources', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO public.departments (id, version, code, name, active, createdat, updatedat) VALUES (3, 1, 'FIN-003', 'Finance & Accounting', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
-- Inserting into the parent table (persons) - IDs 1 through 6 reserved for initial load
INSERT INTO public.persons (id, version, person_type, firstname, lastname, gender, birthdate, deathdate, active, createdat, updatedat) VALUES (1, 1, 'E', 'Carlos', 'Mendes', 'M', '1980-03-15', NULL, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO public.persons (id, version, person_type, firstname, lastname, gender, birthdate, deathdate, active, createdat, updatedat) VALUES (2, 1, 'E', 'Mariana', 'Costa', 'F', '1985-11-22', NULL, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO public.persons (id, version, person_type, firstname, lastname, gender, birthdate, deathdate, active, createdat, updatedat) VALUES (3, 1, 'E', 'Roberto', 'Almeida', 'M', '1990-07-08', NULL, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO public.persons (id, version, person_type, firstname, lastname, gender, birthdate, deathdate, active, createdat, updatedat) VALUES (4, 1, 'E', 'Fernanda', 'Oliveira', 'F', '1995-01-30', NULL, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO public.persons (id, version, person_type, firstname, lastname, gender, birthdate, deathdate, active, createdat, updatedat) VALUES (5, 1, 'E', 'Lucas', 'Pereira', 'M', '1998-09-12', NULL, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
INSERT INTO public.persons (id, version, person_type, firstname, lastname, gender, birthdate, deathdate, active, createdat, updatedat) VALUES (6, 1, 'E', 'Alex', 'Santos', 'O', '1992-05-19', NULL, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
-- Inserting into the child table (employees)
INSERT INTO public.employees (id, hiringdate, register, salary, department_id) VALUES (1, '2015-02-10', 'EMP-101', 12500.00, 1);
INSERT INTO public.employees (id, hiringdate, register, salary, department_id) VALUES (2, '2018-06-01', 'EMP-102', 9200.00, 1);
INSERT INTO public.employees (id, hiringdate, register, salary, department_id) VALUES (3, '2020-09-15', 'EMP-103', 6800.00, 2);
INSERT INTO public.employees (id, hiringdate, register, salary, department_id) VALUES (4, '2022-03-20', 'EMP-104', 4500.00, 2);
INSERT INTO public.employees (id, hiringdate, register, salary, department_id) VALUES (5, '2024-11-05', 'EMP-105', 3100.00, 3);
INSERT INTO public.employees (id, hiringdate, register, salary, department_id) VALUES (6, '2025-08-01', 'EMP-106', 5500.00, 3);
-- 4. Inserting initial emails (person_emails)
INSERT INTO public.person_emails (person_id, email) VALUES (1, 'carlos.mendes@company.com');
INSERT INTO public.person_emails (person_id, email) VALUES (1, 'cmendes.tech@mail.com');
INSERT INTO public.person_emails (person_id, email) VALUES (2, 'mariana.costa@company.com');
INSERT INTO public.person_emails (person_id, email) VALUES (3, 'roberto.almeida@company.com');
INSERT INTO public.person_emails (person_id, email) VALUES (4, 'fernanda.oliveira@company.com');
INSERT INTO public.person_emails (person_id, email) VALUES (5, 'lucas.pereira@company.com');
INSERT INTO public.person_emails (person_id, email) VALUES (6, 'alex.santos@company.com');
-- 5. Inserting initial phones (person_phones)
INSERT INTO public.person_phones (person_id, phone_type, phone_number) VALUES (1, 'M', '+55 19 99101-1001');
INSERT INTO public.person_phones (person_id, phone_type, phone_number) VALUES (1, 'W', '+55 19 3201-1001');
INSERT INTO public.person_phones (person_id, phone_type, phone_number) VALUES (2, 'M', '+55 19 99102-2002');
INSERT INTO public.person_phones (person_id, phone_type, phone_number) VALUES (3, 'M', '+55 19 99103-3003');
INSERT INTO public.person_phones (person_id, phone_type, phone_number) VALUES (4, 'W', '+55 19 3204-4004');
INSERT INTO public.person_phones (person_id, phone_type, phone_number) VALUES (5, 'M', '+55 19 99105-5005');
INSERT INTO public.person_phones (person_id, phone_type, phone_number) VALUES (6, 'M', '+55 19 99106-6006');
