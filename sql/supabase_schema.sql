-- ============================================
-- RetroQuiz Cloud Database Schema
-- For Supabase PostgreSQL
-- ============================================

-- Table 1: Questions
-- Stores all quiz questions
CREATE TABLE IF NOT EXISTS questions (
    id SERIAL PRIMARY KEY,
    question VARCHAR(500) NOT NULL,
    optionA VARCHAR(200) NOT NULL,
    optionB VARCHAR(200) NOT NULL,
    optionC VARCHAR(200) NOT NULL,
    optionD VARCHAR(200) NOT NULL,
    correct_option CHAR(1) NOT NULL CHECK (correct_option IN ('A', 'B', 'C', 'D')),
    difficulty VARCHAR(20) DEFAULT 'MEDIUM',
    category VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Table 2: Players
-- Stores player statistics (No auth data)
CREATE TABLE IF NOT EXISTS players (
    id SERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    total_points INTEGER DEFAULT 0,
    games_played INTEGER DEFAULT 0,
    correct_answers INTEGER DEFAULT 0,
    wrong_answers INTEGER DEFAULT 0,
    no_answers INTEGER DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_played TIMESTAMP
);

-- Table 2b: Users
-- Stores authentication credentials
CREATE TABLE IF NOT EXISTS users (
    id SERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    is_admin BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Table 3: Game Sessions
-- Tracks active and completed quiz sessions
CREATE TABLE IF NOT EXISTS game_sessions (
    id SERIAL PRIMARY KEY,
    session_code VARCHAR(10) UNIQUE NOT NULL,
    host_id INTEGER REFERENCES players(id),
    status VARCHAR(20) DEFAULT 'WAITING',
    question_count INTEGER DEFAULT 10,
    timer_duration INTEGER DEFAULT 15,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    started_at TIMESTAMP,
    ended_at TIMESTAMP
);

-- Table 4: Session Players
-- Links players to game sessions
CREATE TABLE IF NOT EXISTS session_players (
    id SERIAL PRIMARY KEY,
    session_id INTEGER REFERENCES game_sessions(id) ON DELETE CASCADE,
    player_id INTEGER REFERENCES players(id),
    score INTEGER DEFAULT 0,
    rank INTEGER,
    joined_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(session_id, player_id)
);

-- Table 5: Player Answers
-- Records all answers during games
CREATE TABLE IF NOT EXISTS player_answers (
    id SERIAL PRIMARY KEY,
    session_id INTEGER REFERENCES game_sessions(id) ON DELETE CASCADE,
    player_id INTEGER REFERENCES players(id),
    question_id INTEGER REFERENCES questions(id),
    selected_option CHAR(1),
    is_correct BOOLEAN,
    time_taken INTEGER,
    points_earned INTEGER,
    answered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================
-- SAMPLE DATA
-- ============================================

-- Insert 15 sample questions
INSERT INTO questions (question, optionA, optionB, optionC, optionD, correct_option, category, difficulty)
VALUES 
('What year was the first computer mouse invented?', '1964', '1970', '1980', '1990', 'A', 'Technology', 'EASY'),
('Which programming language was created by James Gosling?', 'Python', 'Java', 'C++', 'Ruby', 'B', 'Programming', 'MEDIUM'),
('What does CPU stand for?', 'Central Processing Unit', 'Computer Personal Unit', 'Central Program Utility', 'Computer Processing Utility', 'A', 'Hardware', 'EASY'),
('In what year was Microsoft founded?', '1975', '1980', '1985', '1990', 'A', 'History', 'MEDIUM'),
('What is the maximum value of a byte?', '128', '255', '256', '512', 'B', 'Computer Science', 'MEDIUM'),
('Which company developed the first graphical web browser?', 'Microsoft', 'Netscape', 'Apple', 'IBM', 'B', 'Internet', 'MEDIUM'),
('What does RAM stand for?', 'Random Access Memory', 'Read Access Memory', 'Rapid Access Memory', 'Real Access Memory', 'A', 'Hardware', 'EASY'),
('Who is known as the father of computers?', 'Alan Turing', 'Charles Babbage', 'Bill Gates', 'Steve Jobs', 'B', 'History', 'MEDIUM'),
('What is the binary equivalent of decimal 10?', '1010', '1100', '1001', '1111', 'A', 'Computer Science', 'HARD'),
('Which protocol is used for secure web browsing?', 'HTTP', 'FTP', 'HTTPS', 'SMTP', 'C', 'Networking', 'MEDIUM'),
('What does HTML stand for?', 'Hyper Text Markup Language', 'High Tech Modern Language', 'Home Tool Markup Language', 'Hyperlinks and Text Markup Language', 'A', 'Web Development', 'EASY'),
('In which year was the World Wide Web invented?', '1989', '1991', '1993', '1995', 'A', 'Internet', 'MEDIUM'),
('What is the name of the first electronic computer?', 'ENIAC', 'UNIVAC', 'EDVAC', 'MARK I', 'A', 'History', 'HARD'),
('Which company created the Java programming language?', 'Microsoft', 'Sun Microsystems', 'Oracle', 'IBM', 'B', 'Programming', 'MEDIUM'),
('What does SQL stand for?', 'Structured Query Language', 'Simple Query Language', 'Standard Query Language', 'System Query Language', 'A', 'Database', 'EASY'),
('What does WWW stand for?', 'World Wide Web', 'World Web Wide', 'Wide World Web', 'Web World Wide', 'A', 'Internet', 'EASY'),
('Which of these is NOT a programming language?', 'Python', 'Java', 'HTML', 'C++', 'C', 'Programming', 'EASY'),
('What is the main function of an operating system?', 'Run applications', 'Manage hardware and software', 'Browse the internet', 'Edit documents', 'B', 'Operating Systems', 'MEDIUM'),
('What does USB stand for?', 'Universal Serial Bus', 'Universal System Bus', 'Unified Serial Bus', 'Unified System Bus', 'A', 'Hardware', 'EASY'),
('Which company owns GitHub?', 'Google', 'Microsoft', 'Facebook', 'Amazon', 'B', 'Technology', 'MEDIUM');

-- Create admin account (username: admin, password: admin123)
-- Insert player stats for admin
INSERT INTO players (username, total_points) VALUES ('admin', 0);
-- Insert auth credentials for admin
INSERT INTO users (username, password_hash, is_admin)
VALUES ('admin', 'admin123', TRUE);

-- Create sample players for testing
INSERT INTO players (username, total_points, games_played)
VALUES 
('Player1', 150, 5),
('Player2', 200, 8),
('Player3', 180, 6),
('TestUser', 100, 3);

-- ============================================
-- SUCCESS MESSAGE
-- ============================================
SELECT 'Database setup complete! ✅' AS status,
       (SELECT COUNT(*) FROM questions) AS total_questions,
       (SELECT COUNT(*) FROM players) AS total_players;
