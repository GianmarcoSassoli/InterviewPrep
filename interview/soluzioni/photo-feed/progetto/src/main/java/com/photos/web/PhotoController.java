package com.photos.web;

import com.photos.model.Comment;
import com.photos.model.Photo;
import com.photos.service.FeedService;
import com.photos.service.LikeService;
import com.photos.service.PhotoService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** In every request, {@code as} is the person who is using the application. */
@RestController
@RequestMapping("/api")
class PhotoController {

    record PhotoView(long id, String author, String caption, long likes) {}

    record CommentView(String author, String text) {

        static CommentView of(Comment comment) {
            return new CommentView(comment.getAuthor().getName(), comment.getText());
        }
    }

    record PageView(PhotoView photo, List<CommentView> comments) {}

    record FeedView(List<PhotoView> photos, String next) {}

    private final PhotoService photos;
    private final LikeService likes;
    private final FeedService feeds;

    PhotoController(PhotoService photos, LikeService likes, FeedService feeds) {
        this.photos = photos;
        this.likes = likes;
        this.feeds = feeds;
    }

    @GetMapping("/feed")
    FeedView feed(@RequestParam long as, @RequestParam(required = false) String from) {
        FeedService.Part part = feeds.feed(as, from);
        return new FeedView(part.photos().stream().map(this::view).toList(), part.next());
    }

    @PostMapping("/photos")
    @ResponseStatus(HttpStatus.CREATED)
    PhotoView post(@RequestParam long as, @RequestParam String caption) {
        return view(photos.post(as, caption));
    }

    @GetMapping("/photos/{id}")
    PageView open(@PathVariable long id, @RequestParam long as) {
        PhotoView photo = view(photos.open(as, id));
        return new PageView(
                photo, photos.commentsFor(as, id).stream().map(CommentView::of).toList());
    }

    @DeleteMapping("/photos/{id}")
    void delete(@PathVariable long id, @RequestParam long as) {
        photos.delete(as, id);
    }

    @PutMapping("/photos/{id}/like")
    void like(@PathVariable long id, @RequestParam long as) {
        likes.like(as, id);
    }

    @DeleteMapping("/photos/{id}/like")
    void unlike(@PathVariable long id, @RequestParam long as) {
        likes.unlike(as, id);
    }

    @PostMapping("/photos/{id}/comments")
    void comment(@PathVariable long id, @RequestParam long as, @RequestBody String text) {
        photos.comment(as, id, text);
    }

    private PhotoView view(Photo photo) {
        return new PhotoView(
                photo.getId(), photo.getAuthor().getName(), photo.getCaption(), likes.count(photo));
    }
}
