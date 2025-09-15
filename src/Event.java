
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;


public class Event {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
     
    private int id;
    private String nome;
    private String endereco;
    private EventCategory categoria;
    private LocalDateTime horario;
    private String descricao;
    private Set<String> participantes; // usarnames
    
    public Event(int id, String nome, String endereco, EventCategory categoria, LocalDateTime horario, String descricao){
        
        this.id = id;
        this.nome = nome;
        this.endereco = endereco;
        this.categoria = categoria;
        this.horario = horario;
        this.descricao = descricao;
        this.participantes = new HashSet<>();
    }
    public int getId(){return id;}
    public String getNome(){return nome;}
    public String getEndereco(){return endereco;}
    public EventCategory getCategoria(){return categoria;}
    public LocalDateTime getHorario(){return horario;}
    public String getDescricao(){return descricao;}
    public Set<String> getParticipantes() { return participantes; }
    
    public void addParticipant(String username){ participantes.add(username);}
    public void removeParticipant(String username){participantes.remove(username);}
    public boolean isParticipant(String username){ return participantes.contains(username);}
    
    public boolean IsHappeningNow(){
        LocalDateTime now = LocalDateTime.now();
        //dmdhr
        return now.isEqual(horario) || (now.isAfter(horario) && now.isBefore(horario.plusHours(4)));//ate 4hrs
    }
    public boolean isPast(){
        return LocalDateTime.now().isAfter(horario);
    }
    
    public String serializeForFile(){
        String parts = String.join("|", participantes);
        return String.format("%d;%s;%s;%s;%s;%s;%s",
        id, escape(nome), escape(endereco), categoria.name(), horario.format(FMT), escape(descricao), escape(parts));     
    }
    public static Event deserializeFromFile(String line) {
        try {
            String[] seg = line.split(";", -1);
            if(seg.length < 7) return null;
            int id = integer.parseInt(seg[0]);
            String nome = unescape(seg[1]);
            String endereco = unescape(seg[2]);
            EventCategory cat = EventCategory.valueOf(seg[3]);
            LocalDateTime horario = LocalDateTime.parse(seg[4], FMT);
            String descricao = unescape(seg[5]);
            String participants = unescape(seg[6]);
            
            Event e = new Event(id, nome, endereco, cat, horario, descricao);
            if(!participants.isEmpty()){
                String[] p = participants.split("\\|");
                for (String u : p) if (!u.isBlank()) e.addParticipant(u);                
            }
            return e;
        } catch (Exception ex ) { 
            System.err.println("Erro ao desserializar linha " + ex.getMessage());
            return null;    
        }
    }
    private static String escape(String s){
        return s.replace("\n", "\\n").replace(";", "\\;");
    }
    private static String unescape(String s){
        return s.replace("\\n", "\n").replace("\\;", ";");
    }
    @Override
    public String toString() {
        String when = horario.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        return String.format("[%d] %s - %s (%s) @ %s\nDesc: %s\nParticipantes: %d",
                id, nome, categoria.name(), when, endereco, descricao, participantes.size());
    }
}