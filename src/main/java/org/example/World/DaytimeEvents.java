package org.example.World;

import org.example.Map.GameMap;
import org.example.Map.Interactable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class DaytimeEvents {
    private static final Logger LOG = LoggerFactory.getLogger(DaytimeEvents.class);

    private final Map<Interactable, Event> events = new HashMap<>();
    private final Set<String> eventIds = new HashSet<>();
    private String activeId = "";

    public record Event(String id, String nextId) {}

    public void load(Collection<GameMap> maps, String startId) {
        events.clear();
        eventIds.clear();
        maps.forEach(map -> events.putAll(map.getStoryEvents()));

        Set<String> duplicates = new HashSet<>();
        for (Event event : events.values()) {
            if (!eventIds.add(event.id())) duplicates.add(event.id());
        }
        duplicates.forEach(id -> LOG.warn("Duplicate Tiled eventId: {}", id));
        eventIds.removeAll(duplicates);

        activeId = startId == null ? "" : startId.strip();
        if (!activeId.isEmpty() && !eventIds.contains(activeId)) {
            LOG.warn("Cannot activate Daytime event '{}': no unique Tiled eventId", activeId);
        }
        for (Event event : events.values()) {
            if (!event.nextId().isEmpty() && !eventIds.contains(event.nextId())) {
                LOG.warn("Daytime event '{}' has missing or ambiguous nextEventId '{}'", event.id(), event.nextId());
            }
        }
    }

    public String activeId() {
        return activeId;
    }

    public boolean isActive(Interactable object) {
        Event event = events.get(object);
        return event != null && activeId.equals(event.id()) && eventIds.contains(activeId);
    }

    public Event eventFor(Interactable object) {
        return events.get(object);
    }

    public void complete(Interactable object, Event event) {
        if (events.get(object) == event && isActive(object)
                && (event.nextId().isEmpty() || eventIds.contains(event.nextId()))) {
            activeId = event.nextId();
        }
    }
}
