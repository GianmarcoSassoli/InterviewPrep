package com.drive;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.drive.dto.NewFile;
import com.drive.error.ConflictException;
import com.drive.model.Folder;
import com.drive.model.Level;
import com.drive.model.Person;
import com.drive.service.AccessService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class AccessTest extends DriveTest {

    @Autowired AccessService access;

    @Test
    void aPermissionIsForEverythingInside() {
        Folder photos = folder("Photos", folder("Party", main));

        assertThat(access.level(paola.getId(), photos)).isEqualTo(Level.EDITOR);
    }

    @Test
    void theClosestPermissionCounts() {
        Person sofia = people.save(new Person("Sofia"));
        Folder accounts = folder("Accounts", main);
        allow(sofia, main, Level.EDITOR);
        allow(sofia, accounts, Level.NONE);

        assertThat(access.level(sofia.getId(), folder("2026", accounts))).isEqualTo(Level.NONE);
        assertThat(access.level(sofia.getId(), main)).isEqualTo(Level.EDITOR);
    }

    @Test
    void whoCanOnlyReadDoesNotUpload() {
        Person andrea = people.save(new Person("Andrea"));
        allow(andrea, main, Level.VIEWER);

        assertThatThrownBy(() -> files.upload(andrea.getId(), new NewFile(main.getId(), "a.txt", 1)))
                .isInstanceOf(ConflictException.class);
    }
}
