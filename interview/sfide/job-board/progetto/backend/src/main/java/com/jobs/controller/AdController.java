package com.jobs.controller;

import com.jobs.dto.AdView;
import com.jobs.dto.AdsPage;
import com.jobs.dto.ApplicationView;
import com.jobs.dto.NewAd;
import com.jobs.dto.NewApplication;
import com.jobs.service.AdService;
import com.jobs.service.ApplicationService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ads")
class AdController {

    private final AdService ads;
    private final ApplicationService applications;

    AdController(AdService ads, ApplicationService applications) {
        this.ads = ads;
        this.applications = applications;
    }

    @GetMapping
    AdsPage search(
            @RequestParam(defaultValue = "") String text,
            @RequestParam(defaultValue = "0") int salary,
            @RequestParam(defaultValue = "1") int page) {
        return ads.search(text, salary, page);
    }

    @GetMapping("/words")
    List<String> suggest(@RequestParam String text) {
        return ads.suggest(text);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    AdView publish(@RequestBody NewAd request) {
        return ads.publish(request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void close(@PathVariable long id) {
        applications.close(id);
    }

    @GetMapping("/{id}/applications")
    List<ApplicationView> applications(@PathVariable long id) {
        return applications.of(id);
    }

    @PostMapping("/{id}/applications")
    @ResponseStatus(HttpStatus.CREATED)
    ApplicationView apply(@PathVariable long id, @RequestBody NewApplication request) {
        return applications.apply(id, request);
    }
}
