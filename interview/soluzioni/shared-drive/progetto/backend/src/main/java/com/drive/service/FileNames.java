package com.drive.service;

import java.util.Set;
import org.springframework.stereotype.Component;

/** Finds a name that no other file of the folder has. */
@Component
public class FileNames {

    /** From 'plan.pdf' to 'plan (1).pdf', 'plan (2).pdf' and so on. */
    public String free(String name, Set<String> taken) {
        if (!taken.contains(name)) {
            return name;
        }
        int dot = name.lastIndexOf('.');
        String start = dot > 0 ? name.substring(0, dot) : name;
        String extension = dot > 0 ? name.substring(dot) : "";
        int copy = 1;
        while (taken.contains(start + " (" + copy + ")" + extension)) {
            copy++;
        }
        return start + " (" + copy + ")" + extension;
    }
}
