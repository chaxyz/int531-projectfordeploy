-- DROP DATABASE IF EXISTS itbkk;
-- CREATE DATABASE IF NOT EXISTS itbkk;

-- USE itbkk;

-- -- Start TaskV1 -------------------------------------------------------------------------------------
-- -- DROP TABLE IF EXISTS tasks;
-- -- CREATE TABLE IF NOT EXISTS tasks (
-- --     id INT AUTO_INCREMENT PRIMARY KEY,
-- --     title VARCHAR(100) NOT NULL CHECK (LENGTH(TRIM(title)) > 0),
-- --     description VARCHAR(500) DEFAULT NULL,
-- --     assignees VARCHAR(30) DEFAULT NULL,
-- --     status ENUM('NO_STATUS', 'TO_DO', 'DOING', 'DONE') NOT NULL DEFAULT 'NO_STATUS',
-- --     created_on DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
-- --     updated_on DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
-- -- ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -- INSERT INTO tasks (title, description, assignees, status, created_on, updated_on) VALUES 
-- -- ('TaskTitle1TaskTitle2TaskTitle3TaskTitle4TaskTitle5TaskTitle6TaskTitle7TaskTitle8TaskTitle9TaskTitle0', 'Descripti1Descripti2Descripti3Descripti4Descripti5Descripti6Descripti7Descripti8Descripti9Descripti1Descripti1Descripti2Descripti3Descripti4Descripti5Descripti6Descripti7Descripti8Descripti9Descripti2Descripti1Descripti2Descripti3Descripti4Descripti5Descripti6Descripti7Descripti8Descripti9Descripti3Descripti1Descripti2Descripti3Descripti4Descripti5Descripti6Descripti7Descripti8Descripti9Descripti4Descripti1Descripti2Descripti3Descripti4Descripti5Descripti6Descripti7Descripti8Descripti9Descripti5', 'Assignees1Assignees2Assignees3', 'NO_STATUS', '2024-04-22 09:00:00', '2024-04-22 09:00:00'),
-- -- ('Repository', NULL, NULL, 'TO_DO', '2024-04-22 09:05:00', '2024-04-22 14:00:00'),
-- -- ('ดาต้าเบส', 'ສ້າງຖານຂໍ້ມູນ', 'あなた、彼、彼女 (私ではありません)', 'DOING', '2024-04-22 09:10:00', '2024-04-25 00:00:00'),
-- -- ('_Infrastructure_', '_Setup containers_', 'ไก่งวง กับ เพนกวิน', 'DONE', '2024-04-22 09:15:00', '2024-04-22 10:00:00');
-- -- End TaskV1 -------------------------------------------------------------------------------------

-- -- Start TaskStatus -------------------------------------------------------------------------------------
-- -- DROP TABLE IF EXISTS task_statuses;
-- -- CREATE TABLE task_statuses (
-- --   id INT AUTO_INCREMENT PRIMARY KEY,
-- --   name VARCHAR(50) COLLATE utf8mb4_unicode_ci NOT NULL UNIQUE,
-- --   description VARCHAR(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
-- --   color VARCHAR(10) COLLATE utf8mb4_unicode_ci DEFAULT '#000000',
-- --   is_default TINYINT(1) NOT NULL,
-- --   is_modifiable TINYINT(1) NOT NULL,
-- --   created_on DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
-- --   updated_on DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
-- -- ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -- INSERT INTO task_statuses (name, description, color, is_default, is_modifiable, created_on, updated_on) VALUES
-- -- ('No Status', 'A status has not been assigned', '#000000', 1, 0, '2024-04-22 09:00:00', '2024-04-22 09:00:00'),
-- -- ('To Do', 'The task is included in the project', '#FF0000', 0, 1, '2024-04-22 09:05:00', '2024-04-22 09:05:00'),
-- -- ('In Progress', 'The task is being worked on', '#00FF00', 0, 1, '2024-04-22 09:10:00', '2024-04-22 09:10:00'),
-- -- ('Reviewing', 'The task is being reviewed', '#0000FF', 0, 1, '2024-04-22 09:15:00', '2024-04-22 09:15:00'),
-- -- ('Testing', 'The task is being tested', '#FFFF00', 0, 1, '2024-04-22 09:20:00', '2024-04-22 09:20:00'),
-- -- ('Waiting', 'The task is waiting for a resource', '#00FFFF', 0, 1, '2024-04-22 09:25:00', '2024-04-22 09:25:00'),
-- -- ('Done', 'The task has been completed', '#FF00FF', 0, 0, '2024-04-22 09:30:00', '2024-04-22 09:30:00');
-- -- End TaskStatus -------------------------------------------------------------------------------------

-- -- Start TaskV2 -------------------------------------------------------------------------------------
-- -- DROP TABLE IF EXISTS tasks_v2;
-- -- CREATE TABLE IF NOT EXISTS tasks_v2 (
-- --     id INT AUTO_INCREMENT PRIMARY KEY,
-- --     title VARCHAR(100) NOT NULL CHECK (LENGTH(TRIM(title)) > 0),
-- --     description VARCHAR(500) DEFAULT NULL,
-- --     assignees VARCHAR(30) DEFAULT NULL,
-- --     status_id INT NOT NULL DEFAULT 1,
-- --     created_on DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
-- --     updated_on DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
-- --     FOREIGN KEY (status_id) REFERENCES task_statuses(id)
-- -- ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -- INSERT INTO tasks_v2 (title, description, assignees, status_id, created_on, updated_on) VALUES 
-- -- ('NS01', NULL, NULL, 1, '2024-05-14 09:00:00', '2024-05-14 09:00:00'),
-- -- ('TD01', NULL, NULL, 2, '2024-05-14 09:10:00', '2024-05-14 09:10:00'),
-- -- ('IP01', NULL, NULL, 3, '2024-05-14 09:20:00', '2024-05-14 09:20:00'),
-- -- ('TD02', NULL, NULL, 2, '2024-05-14 09:30:00', '2024-05-14 09:30:00'),
-- -- ('DO01', NULL, NULL, 7, '2024-05-14 09:40:00', '2024-05-14 09:40:00'),
-- -- ('IP02', NULL, NULL, 3, '2024-05-14 09:50:00', '2024-05-14 09:50:00');
-- -- End TaskV2 -------------------------------------------------------------------------------------

-- -- -- Start Sprint 4 -------------------------------------------------------------------------------------
-- -- ALTER TABLE task_statuses ADD COLUMN is_limit TINYINT(1) DEFAULT 0;
-- -- ALTER TABLE task_statuses ADD COLUMN limit_value INT DEFAULT 10;

-- -- UPDATE task_statuses SET is_limit = 0 WHERE name = 'No Status' OR name = 'Done';
-- -- -- End Sprint 4 -------------------------------------------------------------------------------------

-- -- -- Start Sprint 1/2 -------------------------------------------------------------------------------------
-- -- DROP TABLE IF EXISTS `settings`;
-- -- CREATE TABLE `settings` (
-- --   id INT AUTO_INCREMENT PRIMARY KEY,
-- --   `xkey` VARCHAR(50) COLLATE utf8mb4_unicode_ci NOT NULL UNIQUE,
-- --   `value` VARCHAR(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
-- --   created_on DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
-- --   updated_on DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
-- -- ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- -- INSERT INTO `settings` (`xkey`, `value`, created_on, updated_on) VALUES
-- -- ('task_limit', 'true', '2024-05-14 09:00:00', '2024-05-14 09:00:00'),
-- -- ('task_unlimited_status', 'No Status,Done', '2024-05-14 09:10:00', '2024-05-14 09:10:00'),
-- -- ('limit', '10', '2024-05-14 09:20:00', '2024-05-14 09:20:00');
-- -- -- End Sprint 1/2 -------------------------------------------------------------------------------------

-- -- -- Start Sprint 2/2 -------------------------------------------------------------------------------------
-- -- Create table for Board entity
-- DROP TABLE IF EXISTS boards;
-- CREATE TABLE boards (
--     id VARCHAR(36) PRIMARY KEY,
--     created_on DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
--     updated_on DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
--     name VARCHAR(255) NOT NULL,
--     owner_id VARCHAR(255) NOT NULL,
--     CONSTRAINT boards_name_length CHECK (CHAR_LENGTH(name) <= 255)
-- ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- INSERT INTO boards (id, created_on, updated_on, name, owner_id) VALUES
-- ('board_id_1', '2024-05-14 09:00:00', '2024-05-14 09:00:00', 'Board 1', 'owner_id_1'),
-- ('board_id_2', '2024-05-14 09:10:00', '2024-05-14 09:10:00', 'Board 2', 'owner_id_2');

-- -- Create table for TaskStatus entity
-- DROP TABLE IF EXISTS task_statuses;
-- CREATE TABLE task_statuses (
--     id INT AUTO_INCREMENT PRIMARY KEY,
--     created_on DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
--     updated_on DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
--     name VARCHAR(255) NOT NULL UNIQUE,
--     description VARCHAR(500),
--     color VARCHAR(7) NOT NULL DEFAULT '#000000',
--     is_default TINYINT(1) NOT NULL DEFAULT 0,
--     is_modifiable TINYINT(1) NOT NULL DEFAULT 1,
--     board_id VARCHAR(36) NOT NULL,
--     CONSTRAINT task_statuses_name_length CHECK (CHAR_LENGTH(name) <= 255),
--     CONSTRAINT task_statuses_description_length CHECK (CHAR_LENGTH(description) <= 500),
--     CONSTRAINT task_statuses_color_length CHECK (CHAR_LENGTH(color) <= 7),
--     CONSTRAINT fk_task_statuses_board FOREIGN KEY (board_id) REFERENCES boards (id) ON DELETE CASCADE
-- );

-- INSERT INTO task_statuses (name, description, color, is_default, is_modifiable, created_on, updated_on, board_id) VALUES
-- ('No Status', 'A status has not been assigned', '#000000', TRUE, FALSE, '2024-05-14 09:00:00', '2024-05-14 09:00:00', 'board_id_1'),
-- ('To Do', 'The task is included in the project', '#FF0000', FALSE, TRUE, '2024-05-14 09:05:00', '2024-05-14 09:05:00', 'board_id_1'),
-- ('In Progress', 'The task is being worked on', '#00FF00', FALSE, TRUE, '2024-05-14 09:10:00', '2024-05-14 09:10:00', 'board_id_1'),
-- ('Reviewing', 'The task is being reviewed', '#0000FF', FALSE, TRUE, '2024-05-14 09:15:00', '2024-05-14 09:15:00', 'board_id_1'),
-- ('Testing', 'The task is being tested', '#FFFF00', FALSE, TRUE, '2024-05-14 09:20:00', '2024-05-14 09:20:00', 'board_id_1'),
-- ('Waiting', 'The task is waiting for a resource', '#00FFFF', FALSE, TRUE, '2024-05-14 09:25:00', '2024-05-14 09:25:00', 'board_id_1'),
-- ('Done', 'The task has been completed', '#FF00FF', FALSE, FALSE, '2024-05-14 09:30:00', '2024-05-14 09:30:00', 'board_id_1');

-- -- Create table for Task entity
-- DROP TABLE IF EXISTS tasks;
-- CREATE TABLE tasks (
--     id INT AUTO_INCREMENT PRIMARY KEY,
--     created_on DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
--     updated_on DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
--     title VARCHAR(100) NOT NULL,
--     description VARCHAR(500),
--     assignees VARCHAR(30),
--     status_id INT NOT NULL,
--     board_id VARCHAR(36) NOT NULL,
--     owner_id VARCHAR(255) NOT NULL,
--     CONSTRAINT tasks_title_length CHECK (CHAR_LENGTH(title) <= 100),
--     CONSTRAINT tasks_description_length CHECK (CHAR_LENGTH(description) <= 500),
--     CONSTRAINT tasks_assignees_length CHECK (CHAR_LENGTH(assignees) <= 30),
--     CONSTRAINT fk_tasks_status FOREIGN KEY (status_id) REFERENCES task_statuses (id) ON DELETE CASCADE,
--     CONSTRAINT fk_tasks_board FOREIGN KEY (board_id) REFERENCES boards (id) ON DELETE CASCADE
-- );

-- INSERT INTO tasks (title, description, assignees, status_id, created_on, updated_on, board_id, owner_id) VALUES 
-- ('NS01', NULL, NULL, 1, '2024-05-14 09:00:00', '2024-05-14 09:00:00', 'board_id_1', 'owner_id_1'),
-- ('TD01', NULL, NULL, 2, '2024-05-14 09:10:00', '2024-05-14 09:10:00', 'board_id_1', 'owner_id_1'),
-- ('IP01', NULL, NULL, 3, '2024-05-14 09:20:00', '2024-05-14 09:20:00', 'board_id_1', 'owner_id_1'),
-- ('TD02', NULL, NULL, 2, '2024-05-14 09:30:00', '2024-05-14 09:30:00', 'board_id_1', 'owner_id_1'),
-- ('DO01', NULL, NULL, 7, '2024-05-14 09:40:00', '2024-05-14 09:40:00', 'board_id_1', 'owner_id_1'),
-- ('IP02', NULL, NULL, 3, '2024-05-14 09:50:00', '2024-05-14 09:50:00', 'board_id_1', 'owner_id_1');

-- -- Indexes to optimize lookup performance
-- CREATE INDEX idx_task_statuses_board_id ON task_statuses (board_id);
-- CREATE INDEX idx_tasks_status_id ON tasks (status_id);
-- CREATE INDEX idx_tasks_board_id ON tasks (board_id);
-- -- -- End Sprint 2/2 -------------------------------------------------------------------------------------