package com.matchmaking.web;

import com.matchmaking.model.News;
import com.matchmaking.repository.NewsRepository;
import java.time.Clock;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/news")
class NewsController {

    record NewNews(String text) {}

    private final NewsRepository news;
    private final Clock clock;

    NewsController(NewsRepository news, Clock clock) {
        this.news = news;
        this.clock = clock;
    }

    /** The last five, newest first. */
    @GetMapping
    List<News> latest() {
        return news.findTop5ByOrderByPublishedAtDescIdDesc();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    News publish(@RequestBody NewNews request) {
        if (request.text() == null || request.text().isBlank()) {
            throw new IllegalArgumentException("The news needs a text");
        }
        return news.save(new News(request.text().strip(), clock.instant()));
    }
}
