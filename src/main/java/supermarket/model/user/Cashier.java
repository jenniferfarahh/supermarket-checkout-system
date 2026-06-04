package supermarket.model.user;

/**
 * @author Jennifer Farah
 */
public class Cashier extends User {
    private final String firstName;
    private final String lastName;

    public Cashier(String firstName, String lastName, String username, String password) {
        super(username, password);
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
}
