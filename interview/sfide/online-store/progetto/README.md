# Online Store

A shop that sells camping gear online. The same application serves the customers, who fill their cart and pay, and the office, which follows orders, prices and warehouses.

## Store rules

- An order exists only if the payment is accepted. When the card is refused nothing changes: no order, and the pieces stay available.
- The pieces of an order come from the closest warehouse. The next one sends only what is missing.
- A coupon lowers the price only for the customer who writes it, on that cart. It works until its last day included, and it can need a minimum amount.
- When the office changes a price, the orders already made keep the old one.
- When a delivery arrives, the application answers with the new quantity in that warehouse.
- The best sellers are the three products with the most pieces sold, best first.

There is no login: choose who you are at the top of the page.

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

## Ticket STR-205

**From:** Nadia, customer service

A customer called me: her card was refused, but I can see her order here, and the tent she wanted is now sold out. Nobody has bought it! Then another customer asked me why he had paid less than the price on the website. He was happy, but I could not explain it, he had no coupon at all. Something is wrong and I don't know what to tell people.

The ticket is closed when all the tests pass. Please do not change the tests: the original ones are used to check your work.
