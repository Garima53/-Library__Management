USE library_db;

SELECT * FROM books;

INSERT INTO books
(title, author, category, isbn, price, quantity)
VALUES
('Java Complete Reference',
 'Herbert Schildt',
 'Programming',
 'ISBN101',
 599.00,
 5);