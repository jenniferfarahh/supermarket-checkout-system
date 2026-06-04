package supermarket.model.user;

/**
 * @author Jennifer Farah
 */
public abstract class User {
    protected String username;
    protected String password;

    protected User(String username, String password) {
        if (username == null || username.isBlank()) throw new IllegalArgumentException("Username cannot be blank");
        if (password == null || password.isBlank()) throw new IllegalArgumentException("Password cannot be blank");
        this.username = username;
        this.password = password;
    }

    public String getUsername() { return username; }

    public boolean checkPassword(String pwd) {
        return password.equals(pwd);
    }
}
