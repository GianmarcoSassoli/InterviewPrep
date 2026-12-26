package com.orderbook;

import static com.orderbook.OrderBook.Side.BUY;
import static com.orderbook.OrderBook.Side.SELL;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.orderbook.OrderBook.Order;
import com.orderbook.OrderBook.Side;
import com.orderbook.OrderBook.Trade;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class Ticket1HiddenTest {

    private final OrderBook book = new OrderBook();

    private List<String> line(Side side) {
        return book.waiting(side).stream().map(Order::trader).toList();
    }

    @ParameterizedTest
    @EnumSource(Side.class)
    void atTheSamePriceWhoArrivedFirstIsServedFirst(Side side) {
        book.place("Ada", side, 100, 10);
        book.place("Bea", side, 100, 10);
        book.place("Cam", side, 100, 10);
        assertEquals(List.of("Ada", "Bea", "Cam"), line(side));
    }

    @ParameterizedTest
    @EnumSource(Side.class)
    void anOrderServedInPartKeepsItsPlace(Side side) {
        book.place("Ada", side, 100, 30);
        book.place("Bea", side, 100, 10);
        Side other = side == BUY ? SELL : BUY;
        book.place("Zoe", other, 100, 10);
        assertEquals(List.of("Ada", "Bea"), line(side));
        assertEquals(20, book.waiting(side).getFirst().quantity());

        book.place("Zoe", other, 100, 25);
        assertEquals(List.of("Bea"), line(side));
        assertEquals(5, book.waiting(side).getFirst().quantity());
    }

    @ParameterizedTest
    @EnumSource(Side.class)
    void askingForLessKeepsThePlace(Side side) {
        long ada = book.place("Ada", side, 100, 30);
        book.place("Bea", side, 100, 10);
        book.changeQuantity(ada, 20);
        assertEquals(List.of("Ada", "Bea"), line(side));
        assertEquals(20, book.waiting(side).getFirst().quantity());
    }

    @ParameterizedTest
    @EnumSource(Side.class)
    void askingForMoreGoesBehindThoseAtTheSamePrice(Side side) {
        long ada = book.place("Ada", side, 100, 10);
        book.place("Bea", side, 100, 10);
        book.place("Cam", side, side == BUY ? 90 : 110, 10);
        book.changeQuantity(ada, 30);
        assertEquals(List.of("Bea", "Ada", "Cam"), line(side));
    }

    @Test
    void aBetterPriceStillComesFirst() {
        book.place("Ada", SELL, 101, 10);
        book.place("Bea", SELL, 100, 10);
        book.place("Zoe", BUY, 101, 15);
        assertEquals(
                List.of(new Trade("Zoe", "Bea", 100, 10), new Trade("Zoe", "Ada", 101, 5)),
                book.trades());
    }
}
