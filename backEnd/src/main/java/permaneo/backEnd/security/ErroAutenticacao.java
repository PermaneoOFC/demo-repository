package permaneo.backEnd.security;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.MediaType;

public final class ErroAutenticacao {
    private ErroAutenticacao() {}

    public static void responder(HttpServletResponse resposta, int status) throws IOException {
        resposta.setStatus(status);
        resposta.setCharacterEncoding("UTF-8");
        resposta.setContentType(MediaType.APPLICATION_JSON_VALUE);
        String mensagem = status == 401 ? "Autenticação necessária ou inválida." : "Operação não autorizada.";
        resposta.getWriter().write("{\"status\":" + status + ",\"mensagem\":\"" + mensagem + "\",\"erro\":\""
                + (status == 401 ? "Unauthorized" : "Forbidden") + "\"}");
    }
}
