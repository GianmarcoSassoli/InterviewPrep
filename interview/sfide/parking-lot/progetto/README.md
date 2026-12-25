# Parking Lot

The attendant of a small car park uses this application to let vehicles in, send them to a spot and charge them at the exit.

## Parking rules

- Motorbikes, cars and vans have their own zone. In every zone, number 1 is the spot closest to the entrance.
- A vehicle gets the free spot closest to the entrance in its zone. When the zone is full, a motorbike can use a spot for cars and a car can use a spot for vans, never the other way round.
- The first 15 minutes are free. A longer stay costs €2 for every hour that has started, first hour included.
- A stay never costs more than €15 per day. A day is 24 hours from the entrance.
- Residents pay half.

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

## Ticket PRK-58

**From:** Paolo, at the entrance

This morning a van was here for hours and at the exit it had nothing to pay. And I keep sending cars to the far end when there are empty spots right next to me. Drivers are not happy. Can you have a look?

The ticket is closed when all the tests pass. Please do not change the tests: the original ones are used to check your work.
