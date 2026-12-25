package com.drive;

import com.drive.dto.FileItem;
import com.drive.dto.FolderPage;
import com.drive.dto.NewFile;
import com.drive.model.Folder;
import com.drive.model.Level;
import com.drive.model.Permission;
import com.drive.model.Person;
import com.drive.repository.DriveFileRepository;
import com.drive.repository.FileVersionRepository;
import com.drive.repository.FolderRepository;
import com.drive.repository.PermissionRepository;
import com.drive.repository.PersonRepository;
import com.drive.service.FileService;
import com.drive.service.FolderService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** Starts the application with a main folder, where Paola can do everything. */
@SpringBootTest(properties = "drive.sample-data=false")
abstract class DriveTest {

    static final long GIGABYTE = 1024L * 1024 * 1024;

    @Autowired PersonRepository people;
    @Autowired FolderRepository folderRepository;
    @Autowired PermissionRepository permissions;
    @Autowired DriveFileRepository fileRepository;
    @Autowired FileVersionRepository versionRepository;
    @Autowired FolderService folders;
    @Autowired FileService files;

    Person paola;
    Folder main;

    @BeforeEach
    void emptyDrive() {
        versionRepository.deleteAll();
        fileRepository.deleteAll();
        permissions.deleteAll();
        List<Folder> old = folderRepository.findAll();
        old.forEach(folder -> folder.setParent(null));
        folderRepository.saveAll(old);
        folderRepository.deleteAll();
        people.deleteAll();
        paola = people.save(new Person("Paola"));
        main = folder("Drive", null);
        allow(paola, main, Level.EDITOR);
    }

    Folder folder(String name, Folder parent) {
        return folderRepository.save(new Folder(name, parent));
    }

    void allow(Person person, Folder folder, Level level) {
        permissions.save(new Permission(folder, person, level));
    }

    FileItem file(Folder folder, String name) {
        return file(folder, name, 100);
    }

    FileItem file(Folder folder, String name, long bytes) {
        return files.upload(paola.getId(), new NewFile(folder.getId(), name, bytes));
    }

    FolderPage open(Folder folder) {
        return folders.open(paola.getId(), folder.getId());
    }
}
