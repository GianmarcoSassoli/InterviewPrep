# Bank Account

The customers of a small bank use this application to pay, take cash and check their money.

## Bank rules

- A payment needs enough money on the account. In one month of the calendar no more than the limit can go out, cash included.
- The cash machine has notes of 50 and 20 euros. It gives as few notes as possible, and it refuses only the amounts that these notes cannot make.
- The movements go from the newest to the oldest. Next to each one there is the balance right after it.
- A monthly payment is always on the same day. If it starts on the 31st, in the shorter months it is made on the last day.
- When you pay the same amount to the same person again within 3 days, the page asks you if it is a mistake.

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

## Ticket BNK-86

**From:** Bruno, customer

On Sunday I wanted 60 euros from the cash machine and it said that it cannot give me this amount. With 50, 70 and 100 there is no problem, so what is wrong with 60? Then today I tried to pay my dentist, 180 euros, and the application answered that I am over the limit of the month. But this month I only paid the phone! I had to borrow the money from my sister.

The ticket is closed when all the tests pass. Please do not change the tests: the original ones are used to check your work.
