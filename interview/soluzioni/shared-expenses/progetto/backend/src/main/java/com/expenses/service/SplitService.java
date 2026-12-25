package com.expenses.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class SplitService {

    /** Who pays how much, in cents. When the parts cannot be equal, the first people pay a cent more. */
    public Map<Integer, Integer> split(int amount, List<Integer> people) {
        int share = amount / people.size();
        int centsLeft = amount % people.size();

        Map<Integer, Integer> shares = new LinkedHashMap<>();
        for (Integer person : people) {
            shares.put(person, centsLeft > 0 ? share + 1 : share);
            centsLeft--;
        }
        return shares;
    }
}
