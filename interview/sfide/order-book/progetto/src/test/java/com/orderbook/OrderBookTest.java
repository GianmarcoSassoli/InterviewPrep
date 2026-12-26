package com.orderbook;

import static com.orderbook.OrderBook.Side.BUY;
import static com.orderbook.OrderBook.Side.SELL;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.orderbook.OrderBook.Trade;
import java.util.List;
import java.util.OptionalInt;
import org.junit.jupiter.api.Test;

class OrderBookTest {

    private final OrderBook book = new OrderBook();

    @Test
    void anOrderWithNobodyOnTheOtherSideWaits() {
        long id = book.place("Ada", BUY, 100, 10);

        assertEquals(id, book.waiting(BUY).getFirst().id());
        assertTrue(book.trades().isEmpty());
    }

    @Test
    void aBuyerAndASellerTradeAtThePriceOfWhoWasWaiting() {
        book.place("Sam", SELL, 98, 10);
        book.place("Ada", BUY, 100, 10);

        assertEquals(List.of(new Trade("Ada", "Sam", 98, 10)), book.trades());
        assertTrue(book.waiting(BUY).isEmpty());
        assertTrue(book.waiting(SELL).isEmpty());
    }

    @Test
    void theyDoNotTradeIfTheBuyerOffersLess() {
        book.place("Sam", SELL, 101, 10);
        book.place("Ada", BUY, 100, 10);

        assertTrue(book.trades().isEmpty());
    }

    @Test
    void whatIsLeftOfAnOrderKeepsWaiting() {
        book.place("Sam", SELL, 100, 30);
        book.place("Ada", BUY, 100, 10);

        assertEquals(20, book.waiting(SELL).getFirst().quantity());
    }

    @Test
    void aBuyerGetsTheCheapestSharesFirst() {
        book.place("Sam", SELL, 102, 10);
        book.place("Tom", SELL, 100, 10);
        book.place("Ada", BUY, 105, 15);

        assertEquals(
                List.of(new Trade("Ada", "Tom", 100, 10), new Trade("Ada", "Sam", 102, 5)),
                book.trades());
    }

    @Test
    void aSellerGetsTheHighestOfferFirst() {
        book.place("Ada", BUY, 99, 10);
        book.place("Bea", BUY, 101, 10);

        assertEquals(OptionalInt.of(101), book.bestPrice(BUY));
        book.place("Sam", SELL, 95, 10);
        assertEquals(List.of(new Trade("Bea", "Sam", 101, 10)), book.trades());
    }

    @Test
    void aCancelledOrderDoesNotTrade() {
        long id = book.place("Sam", SELL, 100, 10);

        assertTrue(book.cancel(id));
        assertFalse(book.cancel(id));
        book.place("Ada", BUY, 100, 10);
        assertTrue(book.trades().isEmpty());
    }

    @Test
    void theQuantityOfAWaitingOrderCanChange() {
        long id = book.place("Sam", SELL, 100, 10);

        assertTrue(book.changeQuantity(id, 25));
        assertEquals(25, book.waiting(SELL).getFirst().quantity());
        assertFalse(book.changeQuantity(99, 5));
    }

    @Test
    void priceAndQuantityMustBePositive() {
        assertThrows(IllegalArgumentException.class, () -> book.place("Ada", BUY, 0, 10));
        assertThrows(IllegalArgumentException.class, () -> book.place("Ada", BUY, 100, 0));
    }
}
