package com.auction;

import static org.assertj.core.api.Assertions.assertThat;

import com.auction.model.Member;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

/** Many members make an offer for the same lot in the same moment. */
class CrowdTest extends AuctionTest {

    @Test
    void everyOfferCounts() throws Exception {
        List<Member> crowd = IntStream.rangeClosed(1, 8).mapToObj(n -> member("Member " + n)).toList();

        for (int round = 1; round <= 5; round++) {
            long lot = lot("Lot " + round, 60);
            offerTogether(lot, crowd);

            assertThat(view(lot).leader()).isEqualTo("Member 8");
            assertThat(view(lot).price()).isEqualByComparingTo("110");
            assertThat(moneyOf(crowd.get(7))).isEqualTo(1000 - 110 * round);
            assertThat(crowd.subList(0, 7)).allSatisfy(member -> assertThat(moneyOf(member)).isEqualTo(1000));
        }
    }

    /** The first member offers 40 euros, the second one 50 and so on, up to 110. */
    private void offerTogether(long lot, List<Member> crowd) throws InterruptedException {
        CountDownLatch start = new CountDownLatch(crowd.size());
        try (ExecutorService executor = Executors.newFixedThreadPool(crowd.size())) {
            for (int i = 0; i < crowd.size(); i++) {
                Member member = crowd.get(i);
                int max = 40 + 10 * i;
                executor.submit(() -> {
                    start.countDown();
                    start.await();
                    bid(lot, member, max);
                    return null;
                });
            }
        }
    }
}
