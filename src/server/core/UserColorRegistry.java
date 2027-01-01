package server.core;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Allocates and releases the palette colors assigned to chat users. */
public class UserColorRegistry {
    private static final List<String> USER_COLORS = List.of(
            "B03A2E", "CA6F1E", "7D3C98", "218C5B", "2874A6",
            "117A65", "A9326D", "8E5B3A", "717D2A", "566573");

    private final Map<String, UserColor> assignedColors = new HashMap<>();

    public record UserColor(String displayName, String hexColor) { }

    public UserColor allocate(String displayName) {
        String key = displayName.toLowerCase(Locale.ROOT);
        Set<String> inUse = new HashSet<>();
        assignedColors.values().forEach(color -> inUse.add(color.hexColor()));

        String hexColor = USER_COLORS.stream()
                .filter(color -> !inUse.contains(color))
                .findFirst()
                .orElse(USER_COLORS.get(assignedColors.size() % USER_COLORS.size()));
        UserColor assignment = new UserColor(displayName, hexColor);
        assignedColors.put(key, assignment);
        return assignment;
    }

    public UserColor release(String displayName) {
        return assignedColors.remove(displayName.toLowerCase(Locale.ROOT));
    }

    public List<UserColor> snapshot() {
        return List.copyOf(assignedColors.values());
    }
}
