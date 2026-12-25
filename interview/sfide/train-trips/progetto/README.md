# Train Trips

The people who work in the stations of a small railway use this application to find trips, sell tickets and follow the trains that are late.

## Railway rules

- The best trip is the one that arrives first, also if you have to change. If two trips arrive at the same time, the one with fewer changes is better.
- To change from a train to another one takes at least 5 minutes.
- Some trains start in the evening and arrive the day after. In the night people can still take a train that started the day before.
- A ticket is for a part of the way. When somebody gets off, the same seat can be sold again to somebody who gets on there. A train is full for a trip only if at some point of that trip all its seats are taken.
- When a train is late it stays late until its last station, or until somebody writes a new delay for a station further on. All the times in the application are the real ones, with the delays, and a trip never counts on a train that you would miss.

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

## Ticket TRN-164

**From:** Stefano, ticket office in Northport

Two people wanted to go from here to Hillside tomorrow with the Arrow. The application said that it was full, so I sent them away. Then I looked at the names: half of them get off in Oakfield, and the others get on right there! And a lady is angry with me about the Night Star. On her paper it leaves Southgate in the evening and arrives here in the morning of the same day, before it has even started. She asked me if we sell time machines.

The ticket is closed when all the tests pass. Please do not change the tests: the original ones are used to check your work.
