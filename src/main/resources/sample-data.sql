INSERT INTO jobs
(title, company, location, job_type, salary_min, salary_max, last_date, description)
SELECT
'Java Developer',
'Tech Solutions',
'Pune',
'FULL_TIME',
350000,
600000,
DATE '2027-12-31',
'Looking for a Java developer with Core Java and SQL knowledge.'
WHERE NOT EXISTS (
    SELECT 1 FROM jobs
    WHERE title = 'Java Developer'
    AND company = 'Tech Solutions'
);

INSERT INTO jobs
(title, company, location, job_type, salary_min, salary_max, last_date, description)
SELECT
'Software Developer Intern',
'Digital Systems',
'Mumbai',
'INTERNSHIP',
10000,
20000,
DATE '2027-11-30',
'Java internship opportunity for freshers.'
WHERE NOT EXISTS (
    SELECT 1 FROM jobs
    WHERE title = 'Software Developer Intern'
    AND company = 'Digital Systems'
);

INSERT INTO jobs
(title, company, location, job_type, salary_min, salary_max, last_date, description)
SELECT
'Junior SQL Developer',
'Data Solutions',
'Nashik',
'FULL_TIME',
250000,
400000,
DATE '2027-12-15',
'Knowledge of SQL and database management is required.'
WHERE NOT EXISTS (
    SELECT 1 FROM jobs
    WHERE title = 'Junior SQL Developer'
    AND company = 'Data Solutions'
);