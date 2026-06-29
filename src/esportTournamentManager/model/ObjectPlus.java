package esportTournamentManager.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public abstract class ObjectPlus {

    private static final Map<Class<? extends ObjectPlus>, List<ObjectPlus>> allExtents = new LinkedHashMap<>();
    private static int idCounter = 1;

    private final int id;

    protected ObjectPlus() {
        this.id = idCounter++;
        addToExtent();
    }

    protected ObjectPlus(int id) {
        this.id = id;
        if (id >= idCounter) {
            idCounter = id + 1;
        }
        addToExtent();
    }
    private void addToExtent() {
        allExtents.computeIfAbsent(getClass(), c -> new ArrayList<>()).add(this);
    }

    public void removeFromExtent() {
        List<ObjectPlus> extent = allExtents.get(getClass());
        if (extent != null) {
            extent.remove(this);
        }
    }

    @SuppressWarnings("unchecked")
    public static <T extends ObjectPlus> List<T> getExtent(Class<T> type) {
        return Collections.unmodifiableList(
                (List<T>) allExtents.computeIfAbsent(type, c -> new ArrayList<>()));
    }

    public static <T extends ObjectPlus> T findById(Class<T> type, int id) {
        for (T object : getExtent(type)) {
            if (object.getId() == id) {
                return object;
            }
        }
        return null;
    }
    public static void clearAllExtents() {
        allExtents.clear();
        idCounter = 1;
    }

    public int getId() {
        return id;
    }
}
