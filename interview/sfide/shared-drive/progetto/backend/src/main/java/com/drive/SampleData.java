package com.drive;

import com.drive.dto.FileItem;
import com.drive.dto.NewFile;
import com.drive.model.Folder;
import com.drive.model.Level;
import com.drive.model.Permission;
import com.drive.model.Person;
import com.drive.repository.FolderRepository;
import com.drive.repository.PermissionRepository;
import com.drive.repository.PersonRepository;
import com.drive.service.FileService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Fills the in-memory database every time the application starts. */
@Component
@ConditionalOnProperty("drive.sample-data")
class SampleData implements CommandLineRunner {

    private static final long MEGABYTE = 1024 * 1024;

    private final PersonRepository people;
    private final FolderRepository folders;
    private final PermissionRepository permissions;
    private final FileService files;

    SampleData(
            PersonRepository people,
            FolderRepository folders,
            PermissionRepository permissions,
            FileService files) {
        this.people = people;
        this.folders = folders;
        this.permissions = permissions;
        this.files = files;
    }

    private Person paola;

    @Override
    public void run(String... args) {
        paola = people.save(new Person("Paola"));
        Person andrea = people.save(new Person("Andrea"));
        Person sofia = people.save(new Person("Sofia"));

        Folder main = folder("Drive", null);
        permissions.save(new Permission(main, paola, Level.EDITOR));
        permissions.save(new Permission(main, andrea, Level.VIEWER));
        permissions.save(new Permission(main, sofia, Level.VIEWER));

        Folder events = folder("Events", main);
        Folder party = folder("Summer party", events);
        Folder photos = folder("Photos", party);
        folder("Old posters", events);
        Folder accounts = folder("Accounts", main);
        folder("2026", accounts);
        permissions.save(new Permission(events, andrea, Level.EDITOR));
        permissions.save(new Permission(accounts, sofia, Level.NONE));

        file(main, "read me first.txt", 1);
        file(events, "calendar.xlsx", 2);
        file(party, "party film.mp4", 1500);
        file(party, "guest list.xlsx", 1);
        file(photos, "photo of the stage.jpg", 900);
        file(photos, "photo of the band.jpg", 850);
        FileItem budget = file(accounts, "budget.v2.xlsx", 3);
        for (int megabytes = 4; megabytes < 8; megabytes++) {
            files.addVersion(paola.getId(), budget.id(), megabytes * MEGABYTE);
        }
    }

    private Folder folder(String name, Folder parent) {
        return folders.save(new Folder(name, parent));
    }

    private FileItem file(Folder folder, String name, int megabytes) {
        return files.upload(paola.getId(), new NewFile(folder.getId(), name, megabytes * MEGABYTE));
    }
}
