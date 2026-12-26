package com.videos.web;

import com.videos.model.Subtitles;
import com.videos.repository.SubtitlesRepository;
import com.videos.repository.VideoRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/videos/{id}/subtitles/{language}")
class SubtitlesController {

    record SubtitlesView(String language, String text) {}

    private final SubtitlesRepository subtitles;
    private final VideoRepository videos;

    SubtitlesController(SubtitlesRepository subtitles, VideoRepository videos) {
        this.subtitles = subtitles;
        this.videos = videos;
    }

    @GetMapping
    SubtitlesView get(@PathVariable long id, @PathVariable String language) {
        Subtitles found = subtitles.findByVideoIdAndLanguage(id, language).orElseThrow();
        return new SubtitlesView(found.getLanguage(), found.getText());
    }

    @PutMapping
    void write(@PathVariable long id, @PathVariable String language, @RequestBody String text) {
        videos.findById(id).orElseThrow();
        Subtitles one = subtitles.findByVideoIdAndLanguage(id, language)
                .orElseGet(() -> new Subtitles(id, language));
        one.setText(text);
        subtitles.save(one);
    }
}
