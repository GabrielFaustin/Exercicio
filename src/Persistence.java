
import java.io.*;
import java.nio.file.*;
import java.util.*;

public class Persistence {
    private static final String FILENAME = "events.data";

    public static List<Event> loadEvents() {
        List<Event> lista = new ArrayList<>();
        try {
            Path p = Paths.get(FILENAME);
            if (!Files.exists(p)) return lista;
            List<String> lines = Files.readAllLines(p);
            for (String l : lines) {
                Event e = Event.deserializeFromFile(l);
                if (e != null) lista.add(e);
            }
        } catch (IOException ex) {
            System.err.println("Erro lendo events.data: " + ex.getMessage());
        }
        return lista;
    }

    public static void saveEvents(Collection<Event> events) {
        try (BufferedWriter bw = Files.newBufferedWriter(Paths.get(FILENAME))) {
            for (Event e : events) {
                bw.write(e.serializeForFile());
                bw.newLine();
            }
        } catch (IOException ex) {
            System.err.println("Erro salvando events.data: " + ex.getMessage());
        }
    }
}
