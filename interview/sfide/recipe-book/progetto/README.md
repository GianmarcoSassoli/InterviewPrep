# Recipe Book

A family uses this application to keep its recipes, choose what to cook during the week and know what to buy.

## Kitchen rules

- The quantities of a recipe change with the number of people who eat.
- The time of a recipe is the time to prepare it plus the time to cook it. Some recipes are not cooked.
- The shopping list has the ingredients of all the meals of the week, each one only once and with the total quantity. What is already at home is not in the list.
- A recipe can be cooked now when all its ingredients are at home.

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

## Ticket REC-12

**From:** Marta, who cooks for the family

I went shopping with the list of this week and at home I did not have enough flour! I put both the pancakes and the pizza on the menu, so there should have been plenty. And another thing: every recipe opens well, but when I choose the fruit salad the page only says that something went wrong. My kids love it, please help.

The ticket is closed when all the tests pass. Please do not change the tests: the original ones are used to check your work.
