
public class User {
    private String username;
    private String nomeCompleto;
    private String email;
    private String telefone;
    
    public User (String username, String nomeCompleto, String email, String telefone ){
        this.username = username;
        this.nomeCompleto = nomeCompleto;
        this.email = email;
        this.telefone = telefone;
    }
    public String getUsernamer(){return username;}
    public String getNomeCompleto(){return nomeCompleto;}
    public String getEmail(){return email;}
    public String getTelefone(){return telefone;}

 
    @Override
    public String toString() {
    return String.format("%s (%s) -¨%s - %s", nomeCompleto, username, email, telefone);
    }
}
