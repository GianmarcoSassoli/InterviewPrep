package com.photos.web;

import com.photos.model.SavedPhoto;
import com.photos.repository.SavedPhotoRepository;
import com.photos.service.PhotoService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/saved")
class SavedPhotoController {

    private final SavedPhotoRepository saved;
    private final PhotoService photos;

    SavedPhotoController(SavedPhotoRepository saved, PhotoService photos) {
        this.saved = saved;
        this.photos = photos;
    }

    /** The captions, the last one saved first. */
    @GetMapping
    List<String> all(@RequestParam long as) {
        return saved.findByPersonIdOrderByIdDesc(as).stream()
                .map(one -> one.getPhoto().getCaption())
                .toList();
    }

    @PutMapping("/{photo}")
    void save(@PathVariable long photo, @RequestParam long as) {
        if (!saved.existsByPersonIdAndPhotoId(as, photo)) {
            saved.save(new SavedPhoto(as, photos.open(as, photo)));
        }
    }
}
