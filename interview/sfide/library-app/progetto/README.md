# Library desk

The front desk of a small library uses this application to lend books, take them back and keep a waiting list for the books that are out.

## Library rules

- The library owns one copy of each book. A loan lasts 14 days.
- A member can join the waiting list of a book that is not available, once per book. The line follows the order of the requests.
- When a book comes back, it goes to the pickup shelf for the first member in line, who has 3 days to collect it.
- While a book is on the pickup shelf, only that member can borrow it.
- If a member gives up a book that was ready, it goes to the next member in line.

## Run it

Use one terminal for each part. In the `backend` folder:

```
./mvnw spring-boot:run
```

In the `frontend` folder:

```
npm install
npm run dev
```

After changing Java code, stop the backend with Ctrl+C and start it again.

Run the tests with `./mvnw test` in the `backend` folder.

## Ticket LIB-142

**From:** Marta, front desk

When a book comes back, the page never shows it as ready for the person who is waiting for it. Sometimes the wrong person gets it. Can you fix it?

The ticket is closed when all the tests pass. Please do not change the tests: the original ones are used to check your work.
