# Pet Shelter

The volunteers of a shelter use this application to find a home for the animals and to organise the visits of the people who want to meet them.

## Shelter rules

- The animals that have been here the longest come first.
- When you choose a species and a size, you see only the animals that have both.
- The age is in full years, like the one of people. An animal younger than one year has an age in months.
- An animal has only one visit a day, from tomorrow on.
- When an animal is adopted it leaves the list, and all its visits are cancelled.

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

## Ticket SHE-31

**From:** Paolo, volunteer

On Saturday a family came to meet Luna, but Luna had already gone to her new home on Thursday! They drove for two hours and the children were crying. The visit was still in our list. Also, a lady on the phone wanted a small dog. I chose dog and small, and I also got a cat, a rabbit and one very big dog. Can you help us?

The ticket is closed when all the tests pass. Please do not change the tests: the original ones are used to check your work.
