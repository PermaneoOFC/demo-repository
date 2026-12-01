import java.io.Console;
import java.util.Arrays;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/** Gera localmente o hash da senha do primeiro administrador. */
public class GerarHash {
    public static void main(String[] args) {
        Console console = System.console();
        if (console == null) throw new IllegalStateException("Execute em um terminal interativo.");
        char[] senha = console.readPassword("Senha inicial (8 a 72 bytes UTF-8): ");
        try {
            int bytes = new String(senha).getBytes(java.nio.charset.StandardCharsets.UTF_8).length;
            if (senha.length < 8 || bytes > 72) throw new IllegalArgumentException("Tamanho de senha inválido.");
            console.printf("%s%n",new BCryptPasswordEncoder().encode(java.nio.CharBuffer.wrap(senha)));
        } finally {
            Arrays.fill(senha,'\0');
        }
    }
}
