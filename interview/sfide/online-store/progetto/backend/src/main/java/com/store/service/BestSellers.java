package com.store.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import org.springframework.stereotype.Component;

@Component
public class BestSellers {

    /** The products with the most pieces sold, best first. It never keeps more than it needs. */
    public List<Long> top(Map<Long, Integer> piecesByProduct, int howMany) {
        PriorityQueue<Map.Entry<Long, Integer>> best = new PriorityQueue<>(Map.Entry.comparingByValue());
        for (Map.Entry<Long, Integer> product : piecesByProduct.entrySet()) {
            if (best.size() == howMany) {
                best.poll();
            }
            best.add(product);
        }

        List<Map.Entry<Long, Integer>> list = new ArrayList<>(best);
        list.sort(Comparator.comparing(Map.Entry<Long, Integer>::getValue).reversed());
        return list.stream().map(Map.Entry::getKey).toList();
    }
}
