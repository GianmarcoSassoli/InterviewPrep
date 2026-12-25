package com.drive;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.drive.dto.FileItem;
import com.drive.dto.FolderItem;
import com.drive.error.ConflictException;
import com.drive.model.Folder;
import org.junit.jupiter.api.Test;

class FolderServiceTest extends DriveTest {

    @Test
    void aFolderShowsWhatIsInside() {
        Folder events = folder("Events", main);
        folder("Party", events);
        file(events, "calendar.xlsx");

        assertThat(open(events).path()).extracting(FolderItem::name).containsExactly("Drive", "Events");
        assertThat(open(events).folders()).extracting(FolderItem::name).containsExactly("Party");
        assertThat(open(events).files()).extracting(FileItem::name).containsExactly("calendar.xlsx");
    }

    @Test
    void theSizeIsForEverythingInside() {
        Folder events = folder("Events", main);
        file(events, "calendar.xlsx", 200);
        file(folder("Photos", folder("Party", events)), "stage.jpg", 50);

        assertThat(open(main).folders().getFirst().bytes()).isEqualTo(250);
    }

    @Test
    void aFolderMovesWithItsContent() {
        Folder events = folder("Events", main);
        Folder party = folder("Party", main);
        file(party, "guests.xlsx");

        folders.move(paola.getId(), party.getId(), events.getId());

        assertThat(open(events).folders()).extracting(FolderItem::name).containsExactly("Party");
        assertThat(open(party).files()).hasSize(1);
    }

    @Test
    void aFolderCannotGoInsideItself() {
        Folder events = folder("Events", main);

        assertThatThrownBy(() -> folders.move(paola.getId(), events.getId(), events.getId()))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void aFolderCannotGoInsideOneOfItsFolders() {
        Folder events = folder("Events", main);
        Folder photos = folder("Photos", folder("Party", events));

        assertThatThrownBy(() -> folders.move(paola.getId(), events.getId(), photos.getId()))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void whatGoesToTheTrashCanComeBack() {
        Folder events = folder("Events", main);

        folders.moveToTrash(paola.getId(), events.getId());
        assertThat(open(main).folders()).isEmpty();

        folders.restore(paola.getId(), events.getId());
        assertThat(open(main).folders()).hasSize(1);
    }
}
