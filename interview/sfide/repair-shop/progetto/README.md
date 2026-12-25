# Repair Shop

A small shop that repairs phones, tablets and laptops uses this application to organise the work, from the counter to the bench.

## Shop rules

- The spare parts for a job are put aside when the device arrives. If there are not enough, the job is refused. If the customer cancels, the parts go back to the shelf.
- The queue starts with the express jobs, then the fast ones, then the normal ones. Between two jobs with the same urgency, the device that arrived first goes first.
- A repair costs €30 of work for a phone, €40 for a tablet and €60 for a laptop, plus the parts. A fast job costs €10 more, an express one €25 more.
- After the repair, a device goes through the checks for its kind. A customer can ask for one more check, only for their device.
- A device is ready when all its checks are fine. If one is not, it goes back to the bench, and after the new repair the checks start again.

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

## Ticket RPR-19

**From:** Dario, technician

A customer asked me to also check the speaker of her phone, so I added it when she came in. Since then every phone that arrives has the speaker check too, and I did not add it! The list of what I have to repair is strange as well: the first one is right, but then the order makes no sense. Can you take a look?

The ticket is closed when all the tests pass. Please do not change the tests: the original ones are used to check your work.
