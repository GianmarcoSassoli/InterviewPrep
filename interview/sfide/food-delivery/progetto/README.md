# Food Delivery

A small restaurant uses this application to take the orders and send its couriers around the town by bike.

## Restaurant rules

- The restaurant takes orders from 12:00 to 14:30 and from 18:00 to 1:00 in the night.
- All the dishes of an order are cooked at the same time: the food is ready with the slowest dish.
- An order goes to the free courier who gets to the restaurant first. If the courier arrives before the food is ready, he or she waits.
- The couriers take the shortest way along the streets. From a crossing to the next one it takes one minute.
- The minutes of an order go from the call to the door of the customer.
- A courier takes one order at a time, and is free again when the order is delivered or cancelled. After a delivery the courier is at the address of the customer.
- The customer pays the prices of the moment of the order, also if the menu changes later.

On the map R is the restaurant, and the couriers have the first letter of their name.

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

## Ticket FOO-73

**From:** Gina, owner of the restaurant

Friday was a disaster. It was one of those evenings, with many people calling back because they had changed their mind. At ten the application kept saying that all the couriers were busy, and all three of them were sitting in front of me! Then after midnight it told everybody that we were closed, but we are open until one. How much money did I lose? Please help me before next Friday.

The ticket is closed when all the tests pass. Please do not change the tests: the original ones are used to check your work.
