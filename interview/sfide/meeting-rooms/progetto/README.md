# Meeting Rooms

The people of an office use this application to book the meeting rooms, once or every week, and to wait for one when they are all taken.

## Office rules

- A room hosts one meeting at a time, and it needs a seat for everybody. A meeting can start in the same minute in which another one ends.
- A weekly meeting is booked for all the weeks or for none. It is always at the same time, as people read it on the clock of the office.
- When a weekly meeting is stopped, the future ones disappear. Those already held stay in the calendar.
- Who does not find a room can join the waiting list. When a meeting is cancelled, its room goes to the first person in the list whose meeting fits: high priority first and then, with the same priority, who asked first. The others keep waiting.
- A request can become urgent: from then on it has a high priority.
- The page also shows how many rooms are taken at the same time, at the busiest moment of the day.
- For the open day there is only one stage. The programme has as many of the proposed talks as possible, and two talks are never at the same time.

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

## Ticket MTR-118

**From:** Teresa, office manager

Our team meeting is every Monday at 10, and I booked it for the whole year. I was looking at the calendar and for some months it is at another time! Nobody has touched it. Also, yesterday I tried to book a new weekly meeting: the application said no because the room was taken on one of the days, fine. But then I found some of those meetings in the calendar anyway, and now I have to delete them one by one.

The ticket is closed when all the tests pass. Please do not change the tests: the original ones are used to check your work.
