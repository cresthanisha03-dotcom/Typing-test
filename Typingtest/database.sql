CREATE DATABASE IF NOT EXISTS typingtest;
USE typingtest;

CREATE TABLE IF NOT EXISTS users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS test_results (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    wpm DOUBLE NOT NULL,
    accuracy DOUBLE NOT NULL,
    date DATETIME NOT NULL,
    CONSTRAINT fk_test_results_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS training_sessions (
    id INT PRIMARY KEY AUTO_INCREMENT,
    difficulty VARCHAR(20) NOT NULL,
    result VARCHAR(255) NOT NULL
);

-- Add user_id column (ignore error if it already exists)
ALTER TABLE training_sessions ADD COLUMN user_id INT NOT NULL DEFAULT 1;

-- Add foreign key constraint (ignore error if it already exists)
ALTER TABLE training_sessions ADD CONSTRAINT fk_training_sessions_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE;

INSERT INTO users(name) VALUES
('Alice'),
('Brian'),
('Catherine')
ON DUPLICATE KEY UPDATE name = VALUES(name);

INSERT INTO test_results(user_id, wpm, accuracy, date) VALUES
(1, 52.40, 96.30, '2026-03-15 10:30:00'),
(1, 55.10, 97.80, '2026-03-16 14:45:00'),
(2, 48.90, 93.50, '2026-03-17 09:10:00');

INSERT INTO training_sessions(user_id, difficulty, result) VALUES
(1, 'BEGINNER', 'Difficulty: BEGINNER | WPM: 38.20 | Accuracy: 94.50% | Date: 2026-03-15T10:40'),
(1, 'INTERMEDIATE', 'Difficulty: INTERMEDIATE | WPM: 44.00 | Accuracy: 95.90% | Date: 2026-03-16T15:00'),
(2, 'ADVANCED', 'Difficulty: ADVANCED | WPM: 41.75 | Accuracy: 92.10% | Date: 2026-03-17T09:25');
