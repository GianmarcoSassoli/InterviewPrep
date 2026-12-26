package com.matchmaking.web;

import com.matchmaking.dto.RankingRow;
import com.matchmaking.service.RankingService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
class RankingController {

    private static final int MAX_SIZE = 100;

    private final RankingService ranking;

    RankingController(RankingService ranking) {
        this.ranking = ranking;
    }

    @GetMapping("/api/ranking")
    List<RankingRow> ranking(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        if (page < 0 || size < 1 || size > MAX_SIZE) {
            throw new IllegalArgumentException("There is no such page");
        }
        return ranking.page(page, size);
    }
}
