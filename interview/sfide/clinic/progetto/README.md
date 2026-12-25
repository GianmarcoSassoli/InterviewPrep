# Clinic

The front desk of a small clinic uses this application to organise the visits of the doctors and to keep track of the payments.

## Clinic rules

- A visit can start every quarter of an hour, from when the doctor arrives. It has to be over by the time the doctor leaves.
- A doctor sees one patient at a time. Only urgent visits can be booked on top of another one, which then goes on as planned.
- A visit costs €2 per minute. An urgent one costs €30 more.
- Every visit needs the name and the phone number of the patient.
- When a doctor is away, the visits of that day are deleted. The application lists the patients to call.
- Patients can pay in more than one go. The list "To pay" shows the visits already made, until they are paid in full.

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

## Ticket CLN-36

**From:** Giulia, front desk

Mrs. Costa has paid everything, but she is still in the list of the people who have to pay, with a zero next to her name. She was quite upset when I called her. And today a patient waited half an hour outside: the application had told me Dr. Riva was free, but he was still with somebody else. Can you fix it, please?

The ticket is closed when all the tests pass. Please do not change the tests: the original ones are used to check your work.
