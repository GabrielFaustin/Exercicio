
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class EventManager {
    private Map<Integer, Event> events = new HashMap<>();
    private int nextId = 1;

    public EventManager() {
        List<Event> loaded = Persistence.loadEvents();
        for (Event e : loaded) {
            events.put(e.getId(), e);
            nextId = Math.max(nextId, e.getId()+1);
        }
    }

    public Event createEvent(String nome, String endereco, EventCategory cat, LocalDateTime horario, String descricao) {
        Event e = new Event(nextId++, nome, endereco, cat, horario, descricao);
        events.put(e.getId(), e);
        Persistence.saveEvents(events.values());
        return e;
    }

    public List<Event> listAllSorted() {
        return events.values().stream()
                .sorted(Comparator.comparing(Event::getHorario))
                .collect(Collectors.toList());
    }

    public Optional<Event> findById(int id) {
        return Optional.ofNullable(events.get(id));
    }

    public List<Event> listUpcoming() {
        return events.values().stream()
                .filter(e -> !e.isPast())
                .sorted(Comparator.comparing(Event::getHorario))
                .collect(Collectors.toList());
    }

    public List<Event> listPast() {
        return events.values().stream()
                .filter(Event::isPast)
                .sorted(Comparator.comparing(Event::getHorario).reversed())
                .collect(Collectors.toList());
    }

    public List<Event> listUserParticipations(String username) {
        return events.values().stream()
                .filter(e -> e.isParticipant(username))
                .sorted(Comparator.comparing(Event::getHorario))
                .collect(Collectors.toList());
    }

    public boolean participate(int eventId, String username) {
        Event e = events.get(eventId);
        if (e == null) return false;
        e.addParticipant(username);
        Persistence.saveEvents(events.values());
        return true;
    }

    public boolean cancelParticipation(int eventId, String username) {
        Event e = events.get(eventId);
        if (e == null) return false;
        e.removeParticipant(username);
        Persistence.saveEvents(events.values());
        return true;
    }
}
