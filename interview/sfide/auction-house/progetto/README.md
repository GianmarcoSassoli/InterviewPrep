# Auction House

The members of a club use this application to sell old things to one another. They write the most they would pay, and the application makes the offers for them.

## Auction rules

- With only one member interested, the price is the start price.
- The highest maximum wins, but the winner pays just enough to beat the second one: one step more. The step is 5 euros up to 100, 10 euros up to 500 and 25 above.
- Nobody ever pays more than his or her maximum. With the same maximum, who came first wins.
- A new offer must be at least one step above the price. Who is winning can raise the maximum, and the price stays the same.
- The money of your maximum is set aside while you are winning. If somebody beats you it all comes back. If you win, the part above the price comes back when the auction is closed.
- An offer in the last two minutes gives everybody time to answer: the auction ends two minutes after that offer.
- Many members can make an offer for the same thing in the same moment. Every offer counts.
- When the auctions that are over are closed, the things without offers are not sold.
- The last offers for all the things are in one list, with the newest at the top.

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

## Ticket AUC-209

**From:** Carla, member of the club

I love the green lamp, but I am careful with money, so I wrote that I would pay 80 euros at most. Now I am winning and the price is 83! That is not what I said. And I think I am losing money for nothing: my offer for the wall clock was beaten by Nadia, so I should have everything back, but what I can still offer does not add up. I counted three times with my husband.

The ticket is closed when all the tests pass. Please do not change the tests: the original ones are used to check your work.
