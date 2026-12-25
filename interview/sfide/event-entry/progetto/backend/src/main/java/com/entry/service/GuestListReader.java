package com.entry.service;

import com.entry.model.GuestList;
import com.entry.model.GuestList.Guest;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

/** Reads a guest list: on each line a name, a comma and how many people. */
@Component
public class GuestListReader {

    private static final Pattern LINE = Pattern.compile("([^,]+),\\s*([1-9]\\d?)");

    public GuestList read(String text) {
        List<Guest> guests = new ArrayList<>();
        List<String> wrongLines = new ArrayList<>();
        text.lines().map(String::strip).takeWhile(line -> !line.isEmpty()).forEach(line -> {
            Matcher matcher = LINE.matcher(line);
            if (matcher.matches()) {
                guests.add(new Guest(matcher.group(1).strip(), Integer.parseInt(matcher.group(2))));
            } else {
                wrongLines.add(line);
            }
        });
        return new GuestList(guests, wrongLines);
    }
}
