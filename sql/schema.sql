DROP DATABASE IF EXISTS freelance_db;
CREATE DATABASE freelance_db;
USE freelance_db;

-- 1. USERS
CREATE TABLE users (
    user_id   INT AUTO_INCREMENT PRIMARY KEY,
    name      VARCHAR(50)  NOT NULL,
    email     VARCHAR(80)  NOT NULL UNIQUE,
    password  VARCHAR(50)  NOT NULL,
    role      ENUM('CLIENT','FREELANCER','ADMIN') NOT NULL
);

-- 2. TASKS
CREATE TABLE tasks (
    task_id        INT AUTO_INCREMENT PRIMARY KEY,
    title          VARCHAR(100) NOT NULL,
    description    VARCHAR(500),
    category       VARCHAR(50)  NOT NULL,
    budget         DECIMAL(10,2) NOT NULL,
    status         ENUM('OPEN','ASSIGNED','COMPLETED') DEFAULT 'OPEN',
    client_id      INT NOT NULL,
    freelancer_id  INT NULL,
    created_date   DATE DEFAULT (CURRENT_DATE),
    FOREIGN KEY (client_id)     REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (freelancer_id) REFERENCES users(user_id) ON DELETE SET NULL
);

-- 3. APPLICATIONS
CREATE TABLE applications (
    application_id INT AUTO_INCREMENT PRIMARY KEY,
    task_id        INT NOT NULL,
    freelancer_id  INT NOT NULL,
    message        VARCHAR(300),
    status         ENUM('PENDING','ACCEPTED','REJECTED') DEFAULT 'PENDING',
    applied_date   DATE DEFAULT (CURRENT_DATE),
    UNIQUE (task_id, freelancer_id),
    FOREIGN KEY (task_id)       REFERENCES tasks(task_id) ON DELETE CASCADE,
    FOREIGN KEY (freelancer_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- 4. REVIEWS
CREATE TABLE reviews (
    review_id    INT AUTO_INCREMENT PRIMARY KEY,
    task_id      INT NOT NULL,
    reviewer_id  INT NOT NULL,
    reviewee_id  INT NOT NULL,
    rating       INT NOT NULL CHECK (rating BETWEEN 1 AND 5),
    comment      VARCHAR(300),
    FOREIGN KEY (task_id)     REFERENCES tasks(task_id) ON DELETE CASCADE,
    FOREIGN KEY (reviewer_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (reviewee_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- 5. NOTIFICATIONS
CREATE TABLE notifications (
    notification_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id         INT NOT NULL,
    message         VARCHAR(200) NOT NULL,
    is_read         BOOLEAN DEFAULT FALSE,
    created_date    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- ========== SAMPLE DATA ==========
INSERT INTO users (name, email, password, role) VALUES
('Admin',   'admin@mail.com',  'admin123', 'ADMIN'),
('Rahul',   'rahul@mail.com',  'pass123',  'CLIENT'),
('Priya',   'priya@mail.com',  'pass123',  'CLIENT'),
('Amit',    'amit@mail.com',   'pass123',  'FREELANCER'),
('Sneha',   'sneha@mail.com',  'pass123',  'FREELANCER');

INSERT INTO tasks (title, description, category, budget, status, client_id, freelancer_id) VALUES
('Design a logo',        'Simple logo for my bakery',        'Design',   1500.00, 'OPEN',      2, NULL),
('Write 5 blog posts',   'Blogs about healthy food',         'Writing',  2500.00, 'ASSIGNED',  2, 4),
('Fix website bug',      'Contact form is not working',      'Coding',   1000.00, 'COMPLETED', 3, 5),
('Translate document',   'English to Hindi, 3 pages',        'Writing',   800.00, 'OPEN',      3, NULL);

INSERT INTO applications (task_id, freelancer_id, message, status) VALUES
(1, 4, 'I can design this in 2 days.',   'PENDING'),
(1, 5, 'I have 3 years of experience.',  'PENDING'),
(2, 4, 'I love writing about food.',     'ACCEPTED'),
(3, 5, 'I can fix this quickly.',        'ACCEPTED');

INSERT INTO reviews (task_id, reviewer_id, reviewee_id, rating, comment) VALUES
(3, 3, 5, 5, 'Great work, very fast!');

INSERT INTO notifications (user_id, message) VALUES
(2, 'Amit applied for your task: Design a logo'),
(4, 'Your application for Write 5 blog posts was accepted');
