package supermarket.cli;

import supermarket.model.system.Supermarket;

/**
 * @author Jennifer Farah
 */
public class Main {
    public static void main(String[] args) {
        Supermarket supermarket = Supermarket.getInstance();
        CLI cli = new CLI(supermarket);
        cli.loadConfig("my_supermarket.ini"); // silent startup config
        cli.run();
    }
}
