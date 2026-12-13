CREATE TABLE authors (
    id    BIGINT AUTO_INCREMENT PRIMARY KEY,
    name  VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE
);

CREATE TABLE books (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    title          VARCHAR(200)  NOT NULL,
    isbn           VARCHAR(17)   NOT NULL UNIQUE,
    price          DECIMAL(10,2) NOT NULL,
    published_year INT           NOT NULL,
    author_id      BIGINT        NOT NULL,
    version        BIGINT        NOT NULL DEFAULT 0,
    CONSTRAINT fk_books_author FOREIGN KEY (author_id) REFERENCES authors (id)
);

CREATE INDEX idx_books_author ON books (author_id);
