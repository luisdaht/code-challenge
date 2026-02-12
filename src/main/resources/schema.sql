CREATE TABLE IF NOT EXISTS student
(
    id      BIGINT PRIMARY KEY,
    name    VARCHAR(100) NOT NULL,
    surname VARCHAR(100) NOT NULL,
    status  VARCHAR(20)  NOT NULL,
    age     INT          NOT NULL
);