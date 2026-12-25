# Guesthouse

The reception of a small guesthouse uses this application to find a free room, take bookings and change them.

## Booking rules

- Two bookings can never have the same room on the same night. On the day of a departure the room is free again, so another guest can arrive.
- Friday and Saturday nights cost 20% more.
- From 7 nights the whole stay gets 10% off, from 14 nights 20% off.
- When somebody asks for a place, the application offers the three cheapest free rooms with enough beds, cheapest first.
- The dates of a booking can change, if the room is free on the new ones. The price is calculated again.
- A cancelled booking frees the room.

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

## Ticket GST-81

**From:** Elena, reception

Last weekend I found two families in front of the same door, and the application had let me book both. Then the Silvas, who have the Lake room, asked for one more night: it says the room is taken, but they are the ones who are taking it! Can you help me?

The ticket is closed when all the tests pass. Please do not change the tests: the original ones are used to check your work.
