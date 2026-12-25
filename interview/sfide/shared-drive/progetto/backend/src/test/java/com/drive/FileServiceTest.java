package com.drive;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.drive.dto.FileItem;
import com.drive.dto.VersionView;
import com.drive.error.ConflictException;
import com.drive.service.SpaceService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class FileServiceTest extends DriveTest {

    @Autowired SpaceService space;

    @Test
    void onlyTheLastFiveVersionsStay() {
        FileItem plan = file(main, "plan.pdf");
        saveAgain(plan, 5);

        assertThat(files.versions(plan.id())).extracting(VersionView::number).containsExactly(6, 5, 4, 3, 2);
    }

    @Test
    void everyVersionHasItsOwnNumber() {
        FileItem plan = file(main, "plan.pdf");
        saveAgain(plan, 7);

        assertThat(files.versions(plan.id())).extracting(VersionView::number).containsExactly(8, 7, 6, 5, 4);
    }

    @Test
    void allTheVersionsTakeSpace() {
        saveAgain(file(main, "plan.pdf", 100), 2);

        assertThat(space.space().usedBytes()).isEqualTo(300);
    }

    @Test
    void largeFilesAreCountedToo() {
        file(main, "party.mp4", 2 * GIGABYTE);
        file(main, "concert.mp4", GIGABYTE);

        assertThat(space.space().usedBytes()).isEqualTo(3 * GIGABYTE);
    }

    @Test
    void nothingEntersAFullDrive() {
        assertThatThrownBy(() -> file(main, "party.mp4", 11 * GIGABYTE)).isInstanceOf(ConflictException.class);
    }

    private void saveAgain(FileItem file, int times) {
        for (int i = 0; i < times; i++) {
            files.addVersion(paola.getId(), file.id(), 100);
        }
    }
}
