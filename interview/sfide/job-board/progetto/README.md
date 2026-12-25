# Job Board

A small recruiting office uses this application to publish the ads of the companies and to follow the candidates.

## Office rules

- The newest ads come first, five on each page.
- The search finds the ads with your text in the title that can pay at least the salary you write.
- While you type, the page suggests all the words of the open ads that start in the same way, in alphabetical order.
- A candidate goes through the stages Received, Interview, Offer and Hired, one at a time. The company can reject a candidate until the end.
- The candidates of an ad are in order of stage, from the first one to the last, with the rejected ones at the end.
- When an ad is closed nobody can apply any more, and who is still waiting for an answer is rejected.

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

## Ticket JOB-58

**From:** Ilaria, recruiter

This morning I published the ad for the night nurse and it is nowhere on the board! When I open it I only see old ads. The clinic has already called me twice. And there is something wrong with the candidates of the shop assistant too: I send Sofia to the interview, I press the button, and she stays where she was. I tried ten times, also with Elena.

The ticket is closed when all the tests pass. Please do not change the tests: the original ones are used to check your work.
