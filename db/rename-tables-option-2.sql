-- Option 2 (per your request):
--   category   = admin-created course catalog (was: course)
--   course     = student registration table (was: enrollment)
--   course_category = grouping table (was: category)
--
-- Run this in phpMyAdmin inside database `course_registration`.
-- IMPORTANT: Back up your database first.

SET FOREIGN_KEY_CHECKS = 0;

-- 1) Keep old grouping table but rename it
RENAME TABLE `category` TO `course_category`;

-- 2) Rename course catalog table into `category`
RENAME TABLE `course` TO `category`;

-- 3) Rename enrollment/registration table into `course`
RENAME TABLE `enrollment` TO `course`;

-- 4) Rebuild foreign keys defensively (constraint names vary between DBs)
-- Drop ALL existing foreign keys on the renamed tables, then add back the expected ones.

-- Drop FKs on `category`
SET @drop_fk_sql = (
  SELECT GROUP_CONCAT(CONCAT('ALTER TABLE `category` DROP FOREIGN KEY `', CONSTRAINT_NAME, '`') SEPARATOR '; ')
  FROM information_schema.KEY_COLUMN_USAGE
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'category'
    AND REFERENCED_TABLE_NAME IS NOT NULL
);
SET @drop_fk_sql = IFNULL(@drop_fk_sql, 'SELECT 1');
PREPARE stmt FROM @drop_fk_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Drop FKs on `course`
SET @drop_fk_sql = (
  SELECT GROUP_CONCAT(CONCAT('ALTER TABLE `course` DROP FOREIGN KEY `', CONSTRAINT_NAME, '`') SEPARATOR '; ')
  FROM information_schema.KEY_COLUMN_USAGE
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'course'
    AND REFERENCED_TABLE_NAME IS NOT NULL
);
SET @drop_fk_sql = IFNULL(@drop_fk_sql, 'SELECT 1');
PREPARE stmt FROM @drop_fk_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Add back expected FKs
ALTER TABLE `category`
  ADD CONSTRAINT `fk_category_course_category`
  FOREIGN KEY (`category_id`) REFERENCES `course_category`(`id`)
  ON DELETE SET NULL ON UPDATE CASCADE;

ALTER TABLE `course`
  ADD CONSTRAINT `fk_course_student`
  FOREIGN KEY (`student_id`) REFERENCES `student`(`id`)
  ON DELETE CASCADE ON UPDATE CASCADE;

ALTER TABLE `course`
  ADD CONSTRAINT `fk_course_category`
  FOREIGN KEY (`course_id`) REFERENCES `category`(`id`)
  ON DELETE CASCADE ON UPDATE CASCADE;

SET FOREIGN_KEY_CHECKS = 1;
