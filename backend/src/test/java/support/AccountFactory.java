package support;

/**
 * Generates unique ordinary-user accounts for tests. Gmail plus-addressing
 * keeps generated mail in the project owner's inbox while avoiding collisions.
 */
public final class AccountFactory {

    public static final class Account {
        private final String username;
        private final String email;
        private final String password;

        private Account(String username, String email, String password) {
            this.username = username;
            this.email = email;
            this.password = password;
        }

        public String username() {
            return username;
        }

        public String email() {
            return email;
        }

        public String password() {
            return password;
        }
    }

    private AccountFactory() {
    }

    public static Account ordinaryUser() {
        long stamp = System.currentTimeMillis();
        String base = TestConfig.adminEmail().split("@")[0];
        String domain = TestConfig.adminEmail().contains("@")
                ? TestConfig.adminEmail().substring(TestConfig.adminEmail().indexOf('@') + 1)
                : "gmail.com";
        return new Account(
                "qa" + stamp,
                base + "+qa" + stamp + "@" + domain,
                "Qa!Test123456");
    }
}
