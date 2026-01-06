-- ============================================
-- RetroQuiz Database Schema - STANDALONE VERSION
-- SQL Server Compatible
-- Works independently without requiring existing users table
-- ============================================

-- Check if database exists, if not create it
IF NOT EXISTS (SELECT * FROM sys.databases WHERE name = 'RetroDb')
BEGIN
    CREATE DATABASE RetroDb;
END
GO

USE RetroDb;
GO

-- Table: questions
-- Stores quiz questions with 4 options
IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'questions')
BEGIN
    CREATE TABLE questions (
        id INT PRIMARY KEY IDENTITY(1,1),
        question NVARCHAR(500) NOT NULL,
        optionA NVARCHAR(200) NOT NULL,
        optionB NVARCHAR(200) NOT NULL,
        optionC NVARCHAR(200) NOT NULL,
        optionD NVARCHAR(200) NOT NULL,
        correct_option CHAR(1) NOT NULL CHECK (correct_option IN ('A', 'B', 'C', 'D')),
        difficulty NVARCHAR(20) DEFAULT 'MEDIUM',
        category NVARCHAR(50),
        created_at DATETIME DEFAULT GETDATE()
    );
END
GO

-- Table: players
-- Stores player statistics
IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'players')
BEGIN
    CREATE TABLE players (
        id INT PRIMARY KEY IDENTITY(1,1),
        username NVARCHAR(50) UNIQUE NOT NULL,
        total_points INT DEFAULT 0,
        games_played INT DEFAULT 0,
        correct_answers INT DEFAULT 0,
        wrong_answers INT DEFAULT 0,
        no_answers INT DEFAULT 0,
        created_at DATETIME DEFAULT GETDATE(),
        last_played DATETIME
    );
END
GO

-- Table: users
-- Stores authentication credentials
IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'users')
BEGIN
    CREATE TABLE users (
        id INT PRIMARY KEY IDENTITY(1,1),
        username NVARCHAR(50) UNIQUE NOT NULL,
        password_hash NVARCHAR(255) NOT NULL,
        is_admin BIT DEFAULT 0,
        created_at DATETIME DEFAULT GETDATE()
    );
END
GO

-- Table: game_sessions
-- Tracks individual quiz game sessions
-- NOTE: host_id is optional and doesn't require foreign key to users table
IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'game_sessions')
BEGIN
    CREATE TABLE game_sessions (
        id INT PRIMARY KEY IDENTITY(1,1),
        session_code NVARCHAR(10),
        host_id INT NULL, -- Optional, can be linked to users table later
        status NVARCHAR(20) DEFAULT 'WAITING', -- WAITING, ACTIVE, COMPLETED
        created_at DATETIME DEFAULT GETDATE(),
        started_at DATETIME,
        ended_at DATETIME
    );
END
GO

-- Table: session_players
-- Links players to game sessions
IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'session_players')
BEGIN
    CREATE TABLE session_players (
        id INT PRIMARY KEY IDENTITY(1,1),
        session_id INT NOT NULL,
        player_id INT NOT NULL,
        score INT DEFAULT 0,
        rank INT,
        joined_at DATETIME DEFAULT GETDATE(),
        FOREIGN KEY (session_id) REFERENCES game_sessions(id),
        FOREIGN KEY (player_id) REFERENCES players(id)
    );
END
GO


-- Table: player_answers
-- Tracks individual answers during a game session
IF NOT EXISTS (SELECT * FROM sys.tables WHERE name = 'player_answers')
BEGIN
    CREATE TABLE player_answers (
        id INT PRIMARY KEY IDENTITY(1,1),
        session_id INT NOT NULL,
        player_id INT NOT NULL,
        question_id INT NOT NULL,
        selected_option CHAR(1), -- NULL if no answer
        is_correct BIT,
        time_taken INT, -- seconds
        points_earned INT,
        answered_at DATETIME DEFAULT GETDATE(),
        FOREIGN KEY (session_id) REFERENCES game_sessions(id),
        FOREIGN KEY (player_id) REFERENCES players(id),
        FOREIGN KEY (question_id) REFERENCES questions(id)
    );
END
GO

-- ============================================
-- SAMPLE DATA
-- ============================================

-- Insert sample questions
INSERT INTO questions (question, optionA, optionB, optionC, optionD, correct_option, category) VALUES
('What year was the first computer mouse invented?', '1964', '1970', '1980', '1990', 'A', 'Technology'),
('Which programming language was created by James Gosling?', 'Python', 'Java', 'C++', 'Ruby', 'B', 'Programming'),
('What does CPU stand for?', 'Central Processing Unit', 'Computer Personal Unit', 'Central Program Utility', 'Computer Processing Utility', 'A', 'Hardware'),
('In what year was Microsoft founded?', '1975', '1980', '1985', '1990', 'A', 'History'),
('What is the maximum value of a byte?', '128', '255', '256', '512', 'B', 'Computer Science'),
('Which company developed the first graphical web browser?', 'Microsoft', 'Netscape', 'Apple', 'IBM', 'B', 'Internet'),
('What does RAM stand for?', 'Random Access Memory', 'Read Access Memory', 'Rapid Access Memory', 'Real Access Memory', 'A', 'Hardware'),
('Who is known as the father of computers?', 'Alan Turing', 'Charles Babbage', 'Bill Gates', 'Steve Jobs', 'B', 'History'),
('What is the binary equivalent of decimal 10?', '1010', '1100', '1001', '1111', 'A', 'Computer Science'),
('Which protocol is used for secure web browsing?', 'HTTP', 'FTP', 'HTTPS', 'SMTP', 'C', 'Networking'),
('What does HTML stand for?', 'Hyper Text Markup Language', 'High Tech Modern Language', 'Home Tool Markup Language', 'Hyperlinks and Text Markup Language', 'A', 'Web Development'),
('In which year was the World Wide Web invented?', '1989', '1991', '1993', '1995', 'A', 'Internet'),
('What is the name of the first electronic computer?', 'ENIAC', 'UNIVAC', 'EDVAC', 'MARK I', 'A', 'History'),
('Which company created the Java programming language?', 'Microsoft', 'Sun Microsystems', 'Oracle', 'IBM', 'B', 'Programming'),
('What does SQL stand for?', 'Structured Query Language', 'Simple Query Language', 'Standard Query Language', 'System Query Language', 'A', 'Database');

-- Insert sample players
INSERT INTO players (username, total_points, games_played, correct_answers, wrong_answers, no_answers) VALUES
('ProGamer123', 850, 12, 95, 20, 5),
('QuizMaster', 720, 10, 80, 15, 5),
('TechNinja', 680, 9, 75, 18, 7),
('CodeWarrior', 590, 8, 65, 20, 15),
('BrainBox', 540, 7, 60, 15, 10),
('SmartPlayer', 480, 6, 52, 18, 8),
('ThinkFast', 420, 5, 45, 12, 8),
('QuizKing', 380, 5, 42, 15, 10),
('MindBender', 320, 4, 35, 20, 5),
('FastFingers', 280, 3, 30, 10, 5);

