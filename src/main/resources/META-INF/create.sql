-- Indexes to optimize frequent queries (EmployeeDAOImpl and audit filters)
CREATE INDEX IF NOT EXISTS idx_persons_active ON public.persons (active);
CREATE INDEX IF NOT EXISTS idx_persons_type ON public.persons (person_type);
CREATE INDEX IF NOT EXISTS idx_employees_salary ON public.employees (salary);
CREATE INDEX IF NOT EXISTS idx_employees_hiring_date ON public.employees (hiringdate);
-- Additional integrity constraints in the database
ALTER TABLE public.employees ADD CONSTRAINT chk_employees_salary_non_negative CHECK (salary >= 0);
