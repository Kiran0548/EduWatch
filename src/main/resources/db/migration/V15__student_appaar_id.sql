ALTER TABLE students
ADD COLUMN appaar_id VARCHAR(100);

UPDATE students
SET appaar_id = 'APPAAR-CSE2026001'
WHERE id = '77777777-7777-7777-7777-777777777771'
  AND appaar_id IS NULL;

CREATE UNIQUE INDEX uk_students_appaar_id
ON students(appaar_id);
