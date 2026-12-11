ALTER TABLE public.employees DROP CONSTRAINT fk_employees_department_id
ALTER TABLE public.person_emails DROP CONSTRAINT FK_person_emails_person_id
ALTER TABLE public.person_phones DROP CONSTRAINT FK_person_phones_person_id
DROP TABLE public.persons CASCADE
DROP TABLE public.employees CASCADE
DROP TABLE public.departments CASCADE
DROP TABLE public.person_emails CASCADE
DROP TABLE public.person_phones CASCADE
DROP SEQUENCE public.department_seq
DROP SEQUENCE public.person_seq
