# Football League

The teams of a small amateur league use this application to follow the matches and the table.

## League rules

- A win is worth 3 points and a draw 1, at home and away.
- The table is in order of points. With the same points the goal difference counts, then the goals scored, then the name.
- A result can be corrected at any time, for example after a decision of the referee. The table always follows the latest results.
- A team plays only one match a day.
- For each team there are the average goals scored in a match, with two decimals, and the longest run without a defeat: the most matches in a row that it won or drew, also if the run is still going on.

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

## Ticket LEA-44

**From:** Renzo, coach of the Panthers

Two Sundays ago we went to the Tigers and we beat them 3 to 1, our first win! In the list of the matches it is right, but in the table we still have no win at all, and the Tigers are above us. Also, last week the referee changed the result of a match. I wrote the new one and the list shows it, but the table did not move. My players are making jokes about it, please look into this.

The ticket is closed when all the tests pass. Please do not change the tests: the original ones are used to check your work.
