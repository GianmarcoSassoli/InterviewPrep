# Event Entry

The staff of a small jazz festival uses this application at the doors, to check the tickets, to find seats for the groups and to follow the programme.

## Festival rules

- A ticket is for one day of the festival. It lets one person in, only once, also if that person goes away. Capital and small letters in the code are the same, and spaces around it do not matter.
- A day of the festival starts at 6 in the morning and ends at 6 of the morning after. Who arrives in the night uses the ticket of the evening before.
- The hall has a number of places and never more people than that, also when they arrive at many doors together. Who goes away leaves a free place.
- A group sits in one row, in seats next to one another. It gets the first ones, from row A and from number 1.
- The guest list has a name, a comma and the number of people on each line. Every person gets a ticket. A wrong line is shown again, and does not stop the others. Empty lines do not matter.
- The busiest 15 minutes are the ones in which the most people came in. They can start at any minute.
- The programme tells who is on stage at any moment.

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

## Ticket EVE-131

**From:** Omar, responsible for the doors

Two things from last night. First, two people came in with the same ticket! I don't know how: this morning I tried with a ticket of mine, twice, and the second time it was refused, as it should be. Then, after midnight, people were still arriving for the last shows and we had to send them home: the application said their ticket was for another day. They had the right ticket, and they were really angry with us.

The ticket is closed when all the tests pass. Please do not change the tests: the original ones are used to check your work.
