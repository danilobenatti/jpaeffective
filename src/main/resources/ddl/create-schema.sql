CREATE TABLE public.persons (ID BIGINT NOT NULL, person_type char(1), active BOOLEAN NOT NULL, birthdate DATE NOT NULL, createdat timestamptz, deathdate DATE, firstname VARCHAR(255) NOT NULL, gender char(1), lastname VARCHAR(255) NOT NULL, updatedat timestamptz, VERSION BIGINT, PRIMARY KEY (ID))
CREATE TABLE public.employees (ID BIGINT NOT NULL, hiringdate DATE NOT NULL, register VARCHAR(20) NOT NULL UNIQUE, salary DECIMAL(18,2) NOT NULL, department_id BIGINT, PRIMARY KEY (ID))
CREATE TABLE public.departments (ID BIGINT NOT NULL, ACTIVE BOOLEAN NOT NULL, CODE VARCHAR(10) NOT NULL UNIQUE, CREATEDAT timestamptz, NAME VARCHAR(100) NOT NULL, UPDATEDAT timestamptz, VERSION BIGINT, PRIMARY KEY (ID))
CREATE TABLE public.person_emails (person_id BIGINT NOT NULL  /*  */ , email VARCHAR(150) NOT NULL)
CREATE TABLE public.person_phones (person_id BIGINT NOT NULL  /*  */ , phone_number VARCHAR(20) NOT NULL, phone_type char(1))
ALTER TABLE public.employees ADD CONSTRAINT fk_employees_department_id FOREIGN KEY (department_id) REFERENCES departments (ID)
ALTER TABLE public.person_emails ADD CONSTRAINT FK_person_emails_person_id FOREIGN KEY (person_id) REFERENCES public.persons (ID) ON DELETE CASCADE
ALTER TABLE public.person_phones ADD CONSTRAINT FK_person_phones_person_id FOREIGN KEY (person_id) REFERENCES public.persons (ID) ON DELETE CASCADE
CREATE SEQUENCE public.department_seq INCREMENT BY 50 START WITH 59
CREATE SEQUENCE public.person_seq INCREMENT BY 50 START WITH 59
