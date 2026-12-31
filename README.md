# Library Tracker

A web app to manage a small library: books, members, loans and late fines.

![App screenshot](screenshot.png)

## Features

- Add, search and delete books (books with loan history cannot be deleted)
- Register members
- Lend books for 14 days and take returns
- Fine of Rs 5 for each late day
- Loan history
- Paginated book list
- Safe borrowing with optimistic locking (`@Version`)
- Input validation and readable error messages

## Tech stack

Java 17+, Spring Boot 4.2.0, Spring Web MVC, Spring Data JPA (Hibernate), MySQL 8, Lombok, Maven, HTML, CSS, JavaScript, JUnit 6, H2 (tests)

## How to run

1. Install JDK 17+, MySQL 8 and Maven 3.6.3+ (or use IntelliJ IDEA).
2. Clone the repository and open the folder.
3. Set `DB_USER` and `DB_PASSWORD` if your MySQL login is not `root` / `root`.
4. Start MySQL.
5. Run `LibraryApplication`, or `mvn spring-boot:run`.
6. Open http://localhost:8080

The `library_v2` database is created automatically if your MySQL user has permission. Sample books and members are added when the tables are empty.

## API

| Method | URL | Purpose |
|---|---|---|
| GET | `/api/books?q=&page=0&size=5` | List or search books |
| POST | `/api/books` | Add a book |
| POST | `/api/books/{id}/borrow` | Lend a book, body `{"memberId": 1}` |
| POST | `/api/books/{id}/return` | Return a book |
| DELETE | `/api/books/{id}` | Delete a book |
| GET | `/api/members` | List members |
| POST | `/api/members` | Register a member |
| GET | `/api/loans?page=0&size=5` | Loan history |

## Tests

```
mvn test
```

Tests use an in-memory H2 database, so MySQL is not needed.

## Future improvements

- Login with librarian and member roles (Spring Security)
- Edit book and member details
