package com.streaming.web;

import com.streaming.model.Stream;
import com.streaming.service.KeepWatchingService;
import com.streaming.service.KeepWatchingService.Proposal;
import com.streaming.service.StreamService;
import java.time.LocalDateTime;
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
@RequestMapping("/api/accounts/{id}")
class WatchingController {

    record ScreenView(String device, String show) {

        static ScreenView of(Stream stream) {
            return new ScreenView(stream.getDevice(), stream.getVideo().getShow());
        }
    }

    private final StreamService streams;
    private final KeepWatchingService keepWatching;

    WatchingController(StreamService streams, KeepWatchingService keepWatching) {
        this.streams = streams;
        this.keepWatching = keepWatching;
    }

    @GetMapping("/screens")
    List<ScreenView> screens(@PathVariable long id) {
        return streams.watchingNow(id).stream().map(ScreenView::of).toList();
    }

    @PostMapping("/screens/{device}")
    void start(@PathVariable long id, @PathVariable String device, @RequestParam long video) {
        streams.start(id, device, video);
    }

    @PutMapping("/screens/{device}")
    void signal(@PathVariable long id, @PathVariable String device) {
        streams.signal(id, device);
    }

    @DeleteMapping("/screens/{device}")
    void stop(@PathVariable long id, @PathVariable String device) {
        streams.stop(id, device);
    }

    @PutMapping("/progress/{video}")
    void progress(
            @PathVariable long id,
            @PathVariable long video,
            @RequestParam int minute,
            @RequestParam LocalDateTime at) {
        keepWatching.save(id, video, minute, at);
    }

    @GetMapping("/keep-watching")
    List<Proposal> keepWatching(@PathVariable long id) {
        return keepWatching.proposalsFor(id);
    }
}
