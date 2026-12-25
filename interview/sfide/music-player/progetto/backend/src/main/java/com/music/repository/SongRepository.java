package com.music.repository;

import com.music.model.Song;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SongRepository extends JpaRepository<Song, Long> {

    List<Song> findAllByOrderByTitleAscArtistAsc();
}
