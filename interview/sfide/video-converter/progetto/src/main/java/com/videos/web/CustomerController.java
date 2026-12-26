package com.videos.web;

import com.videos.model.Notice;
import com.videos.repository.NoticeRepository;
import com.videos.service.VideoService;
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
@RequestMapping("/api")
class CustomerController {

    private final VideoService videos;
    private final NoticeRepository notices;

    CustomerController(VideoService videos, NoticeRepository notices) {
        this.videos = videos;
        this.notices = notices;
    }

    @PostMapping("/customers/{id}/videos")
    @ResponseStatus(HttpStatus.CREATED)
    VideoView upload(@PathVariable long id, @RequestParam String title, @RequestBody byte[] file) {
        return VideoView.of(videos.upload(id, title, file));
    }

    @GetMapping("/customers/{id}/videos")
    List<VideoView> videos(@PathVariable long id) {
        return videos.videosOf(id).stream().map(VideoView::of).toList();
    }

    @GetMapping("/customers/{id}/notices")
    List<String> notices(@PathVariable long id) {
        return notices.findByCustomerIdOrderById(id).stream().map(Notice::getText).toList();
    }

    @GetMapping("/videos/{id}/file")
    byte[] file(@PathVariable long id) {
        return videos.file(id);
    }

    @DeleteMapping("/videos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable long id) {
        videos.delete(id);
    }
}
