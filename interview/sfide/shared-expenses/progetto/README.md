# Shared Expenses

Friends who travel together use this application to write down what they spend and to know who has to give money back to whom.

## Rules

- One person pays an expense and some people share it. The payer can also be out of it, for example when buying tickets for the others.
- An expense is split into equal parts. When the parts cannot be equal, the first people in the list pay one cent more, so nothing gets lost.
- "Settle up" says how to make everybody even: the person who owes the most pays the one who gets back the most, and so on until nobody owes anything.
- A person can be removed from a trip only when they are even.
- The expenses of the newest day come first. On the same day they stay in the order in which they were written.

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

## Ticket EXP-64

**From:** Marco, organiser of the Porto trip

Ugo went home early, he had already paid his part, so I removed him from the trip. Now Sara is gone and Ugo is still there! Also, at the end of a trip we do what "Settle up" says and somebody always gets back less than they should. Last time it was me. Can you have a look?

The ticket is closed when all the tests pass. Please do not change the tests: the original ones are used to check your work.
