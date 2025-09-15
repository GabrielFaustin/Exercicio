
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class Main {
    private static Scanner sc = new Scanner(System.in);
    private static EventManager manager = new EventManager();
    private static Map<String, User> users = new HashMap<>(); // simples storage em memória
    private static User currentUser = null;

    public static void main(String[] args) {
        System.out.println("=== Bem-vindo ao Sistema de Eventos da Cidade ===");
        loadSampleUsers();
        while (true) {
            if (currentUser == null) loginMenu();
            else mainMenu();
        }
    }

    private static void loadSampleUsers() {
        // apenas exemplo; em um projeto real, salvar/ler users de arquivo
        users.put("alice", new User("alice","Alice Silva","alice@example.com","(11)99999-0001"));
        users.put("bob", new User("bob","Bob Souza","bob@example.com","(11)99999-0002"));
    }

    private static void loginMenu() {
        System.out.println("\n1) Entrar\n2) Cadastrar novo usuário\n0) Sair");
        System.out.print("> ");
        String op = sc.nextLine();
        switch (op) {
            case "1": doLogin(); break;
            case "2": doRegister(); break;
            case "0": exitProgram(); break;
            default: System.out.println("Opção inválida.");
        }
    }

    private static void doLogin() {
        System.out.print("Username: ");
        String u = sc.nextLine().trim();
        if (users.containsKey(u)) {
            currentUser = users.get(u);
            System.out.println("Olá, " + currentUser.getNomeCompleto());
        } else {
            System.out.println("Usuário não encontrado.");
        }
    }

    private static void doRegister() {
        System.out.print("Escolha um username: ");
        String username = sc.nextLine().trim();
        if (username.isBlank() || users.containsKey(username)) {
            System.out.println("Username inválido ou já existe.");
            return;
        }
        System.out.print("Nome completo: ");
        String nome = sc.nextLine().trim();
        System.out.print("Email: ");
        String email = sc.nextLine().trim();
        System.out.print("Telefone: ");
        String tel = sc.nextLine().trim();
        User u = new User(username, nome, email, tel);
        users.put(username, u);
        currentUser = u;
        System.out.println("Cadastro realizado. Bem-vindo, " + nome);
    }

    private static void mainMenu() {
        System.out.println("\n--- Menu Principal (Usuário: " + currentUser.getUsernamer()+ ") ---");
        System.out.println("1) Criar evento");
        System.out.println("2) Listar todos eventos (ordenado por horário)");
        System.out.println("3) Listar eventos próximos / verificar agora");
        System.out.println("4) Listar eventos já ocorridos");
        System.out.println("5) Participar de evento");
        System.out.println("6) Cancelar participação");
        System.out.println("7) Ver meus eventos confirmados");
        System.out.println("8) Ver meus dados");
        System.out.println("9) Fazer logout");
        System.out.println("0) Sair");
        System.out.print("> ");
        String op = sc.nextLine();
        switch (op) {
            case "1": createEventFlow(); break;
            case "2": listAll(); break;
            case "3": listUpcomingAndNow(); break;
            case "4": listPast(); break;
            case "5": participateFlow(); break;
            case "6": cancelFlow(); break;
            case "7": listMyEvents(); break;
            case "8": System.out.println(currentUser); break;
            case "9": currentUser = null; break;
            case "0": exitProgram(); break;
            default: System.out.println("Opção inválida.");
        }
    }

    private static void createEventFlow() {
        System.out.print("Nome do evento: ");
        String nome = sc.nextLine();
        System.out.print("Endereço: ");
        String endereco = sc.nextLine();
        System.out.println("Escolha categoria:");
        EventCategory.printAll();
        System.out.print("Número da categoria: ");
        int c = Integer.parseInt(sc.nextLine());
        EventCategory cat = EventCategory.fromInt(c);
        System.out.print("Horário (formato YYYY-MM-DDTHH:MM, ex: 2025-09-15T20:00): ");
        String h = sc.nextLine();
        LocalDateTime horario;
        try {
            horario = LocalDateTime.parse(h);
        } catch (Exception ex) {
            System.out.println("Formato inválido. Cancelando criação.");
            return;
        }
        System.out.print("Descrição: ");
        String desc = sc.nextLine();
        Event e = manager.createEvent(nome, endereco, cat, horario, desc);
        System.out.println("Evento criado: " + e);
    }

    private static void listAll() {
        List<Event> list = manager.listAllSorted();
        if (list.isEmpty()) System.out.println("Nenhum evento cadastrado.");
        else for (Event e : list) {
            System.out.println(e);
            printStatus(e);
            System.out.println("--------------------");
        }
    }

    private static void listUpcomingAndNow() {
        List<Event> list = manager.listUpcoming();
        if (list.isEmpty()) System.out.println("Nenhum evento futuro encontrado.");
        else for (Event e : list) {
            System.out.println(e);
            printStatus(e);
            System.out.println("------------------");
        }
    }

    private static void listPast() {
        List<Event> list = manager.listPast();
        if (list.isEmpty()) System.out.println("Nenhum evento passado.");
        else for (Event e : list) {
            System.out.println(e);
            System.out.println("------------------");
        }
    }

    private static void participateFlow() {
        System.out.print("ID do evento que deseja participar: ");
        int id = Integer.parseInt(sc.nextLine());
        Optional<Event> oe = manager.findById(id);
        if (oe.isEmpty()) { System.out.println("Evento não encontrado."); return; }
        Event e = oe.get();
        if (e.isParticipant(currentUser.getUsernamer())) {
            System.out.println("Você já está inscrito neste evento.");
            return;
        }
        manager.participate(id, currentUser.getUsernamer());
        System.out.println("Inscrição confirmada.");
    }

    private static void cancelFlow() {
        System.out.print("ID do evento que deseja cancelar participação: ");
        int id = Integer.parseInt(sc.nextLine());
        Optional<Event> oe = manager.findById(id);
        if (oe.isEmpty()) { System.out.println("Evento não encontrado."); return; }
        Event e = oe.get();
        if (!e.isParticipant(currentUser.getUsernamer())) {
            System.out.println("Você não está inscrito neste evento.");
            return;
        }
        manager.cancelParticipation(id, currentUser.getUsernamer());
        System.out.println("Participação cancelada.");
    }

    private static void listMyEvents() {
        List<Event> list = manager.listUserParticipations(currentUser.getUsernamer());
        if (list.isEmpty()) System.out.println("Você não confirmou presença em nenhum evento.");
        else {
            for (Event e : list) {
                System.out.println(e);
                printStatus(e);
                System.out.println("-----");
            }
        }
    }

    private static void printStatus(Event e) {
        if (e.IsHappeningNow()) System.out.println("STATUS: OCORRENDO AGORA");
        else if (e.isPast()) System.out.println("STATUS: JÁ OCORREU");
        else System.out.println("STATUS: FUTURO (ainda não ocorreu)");
    }

    private static void exitProgram() {
        System.out.println("Saindo. Salvando dados...");
        // Persistence.saveEvents(manager.listAllSorted()); // já salvo após cada operação no manager
        System.exit(0);
    }
}

