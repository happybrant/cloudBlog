import org.junit.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * @author fucong
 * @description To do
 * @since 2026/09/07 20:34
 */
public class Tests {
    @Test
    public void testBcrypt() {
        String password = "123456";
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        System.out.println(encoder.encode(password));
        System.out.println(encoder.matches("123456","$2a$10$O4tgKM3nB7YgEZEpaiO1DePFMydpFfZTgzbvofiJDOsPHbP5roNHa1"));
    }
}
