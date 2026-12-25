package com.repairs.service;

import com.repairs.model.DeviceKind;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

/** The checks that every device goes through before it is given back. */
@Component
public class CheckLists {

    private final Map<DeviceKind, List<String>> standard = new EnumMap<>(DeviceKind.class);

    public CheckLists() {
        add("It switches on", DeviceKind.PHONE, DeviceKind.TABLET, DeviceKind.LAPTOP);
        add("The battery charges", DeviceKind.PHONE, DeviceKind.TABLET, DeviceKind.LAPTOP);
        add("The screen answers to touch", DeviceKind.PHONE, DeviceKind.TABLET);
        add("Calls work", DeviceKind.PHONE);
        add("All the keys work", DeviceKind.LAPTOP);
    }

    private void add(String check, DeviceKind... devices) {
        for (DeviceKind device : devices) {
            standard.computeIfAbsent(device, kind -> new ArrayList<>()).add(check);
        }
    }

    /** The list for a device: the standard checks and, if there is one, the extra check at the end. */
    public List<String> forDevice(DeviceKind device, String extraCheck) {
        List<String> checks = new ArrayList<>(standard.get(device));
        if (extraCheck != null && !extraCheck.isBlank()) {
            checks.add(extraCheck.strip());
        }
        return checks;
    }
}
