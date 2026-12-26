package com.photos.web;

import com.photos.service.NoticeService;
import com.photos.service.Relations;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
class PersonController {

    private final Relations relations;
    private final NoticeService notices;

    PersonController(Relations relations, NoticeService notices) {
        this.relations = relations;
        this.notices = notices;
    }

    @PutMapping("/people/{id}/follow")
    void follow(@PathVariable long id, @RequestParam long as) {
        relations.follow(as, id);
    }

    @DeleteMapping("/people/{id}/follow")
    void unfollow(@PathVariable long id, @RequestParam long as) {
        relations.unfollow(as, id);
    }

    @PutMapping("/people/{id}/block")
    void block(@PathVariable long id, @RequestParam long as) {
        relations.block(as, id);
    }

    @DeleteMapping("/people/{id}/block")
    void unblock(@PathVariable long id, @RequestParam long as) {
        relations.unblock(as, id);
    }

    @GetMapping("/notices")
    List<String> notices(@RequestParam long as) {
        return notices.newFor(as);
    }

    @PostMapping("/notices/read")
    void readAll(@RequestParam long as) {
        notices.readAll(as);
    }
}
