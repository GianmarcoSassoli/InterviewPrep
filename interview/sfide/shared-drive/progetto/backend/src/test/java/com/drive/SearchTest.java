package com.drive;

import static org.assertj.core.api.Assertions.assertThat;

import com.drive.dto.FileItem;
import com.drive.dto.FoundFile;
import com.drive.model.Folder;
import com.drive.service.SearchService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class SearchTest extends DriveTest {

    @Autowired SearchService search;

    @Test
    void theSearchLooksInAllTheFolders() {
        file(folder("Party", folder("Events", main)), "Guest List.xlsx");
        file(main, "calendar.xlsx");

        assertThat(search.search("list")).extracting(FoundFile::folder).containsExactly("Party");
    }

    @Test
    void whatIsInTheTrashIsNotFound() {
        Folder events = folder("Events", main);
        file(folder("Photos", folder("Party", events)), "stage.jpg");

        folders.moveToTrash(paola.getId(), events.getId());

        assertThat(search.search("stage")).isEmpty();
    }

    @Test
    void twoFilesHaveAFolderInCommon() {
        Folder events = folder("Events", main);
        FileItem stage = file(folder("Party", events), "stage.jpg");
        FileItem poster = file(folder("Posters", events), "poster.pdf");

        assertThat(search.commonFolder(stage.id(), poster.id()).name()).isEqualTo("Events");
    }

    @Test
    void theCommonFolderCanBeTheOneOfAFile() {
        Folder events = folder("Events", main);
        FileItem calendar = file(events, "calendar.xlsx");
        FileItem stage = file(folder("Party", events), "stage.jpg");

        assertThat(search.commonFolder(calendar.id(), stage.id()).name()).isEqualTo("Events");
        assertThat(search.commonFolder(stage.id(), calendar.id()).name()).isEqualTo("Events");
    }
}
