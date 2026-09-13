package model;

/**
 * Representa a tabela users do banco de dados.
 */
public class User {
    private int id;
    private String username;
    private String password;
    private String email;
    private String contact;
    private String usertype;

    public User() {
    }

    public User(int id, String username, String password, String email, String contact, String usertype) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.email = email;
        this.contact = contact;
        this.usertype = usertype;
    }

    public User(String username, String password, String email, String contact, String usertype) {
        this(0, username, password, email, contact, usertype);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }

    public String getUsertype() { return usertype; }
    public void setUsertype(String usertype) { this.usertype = usertype; }
}
