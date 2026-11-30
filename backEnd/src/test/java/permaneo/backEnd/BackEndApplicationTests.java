package permaneo.backEnd;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.http.MediaType;
import tools.jackson.databind.ObjectMapper;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@org.springframework.test.context.TestExecutionListeners({
        org.springframework.test.context.web.ServletTestExecutionListener.class,
        org.springframework.test.context.support.DependencyInjectionTestExecutionListener.class,
        org.springframework.test.context.transaction.TransactionalTestExecutionListener.class
})
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BackEndApplicationTests {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate banco;
    @Autowired PasswordEncoder senhas;
    @Autowired ObjectMapper json;
    private int escola;
    private String email;
    private String senha;
    private String token;

    @DynamicPropertySource
    static void baseIsolada(DynamicPropertyRegistry registro) {
        String url = System.getenv("TEST_DB_URL");
        if (url==null) throw new IllegalStateException("Defina TEST_DB_URL com o JDBC de uma base MySQL exclusiva para testes.");
        registro.add("spring.datasource.url",() -> url);
        registro.add("spring.datasource.username",() -> System.getenv("TEST_DB_USER"));
        registro.add("spring.datasource.password",() -> Objects.toString(System.getenv("TEST_DB_PASSWORD"),""));
        registro.add("jwt.secret",() -> Base64.getEncoder().encodeToString(UUID.randomUUID().toString().getBytes(java.nio.charset.StandardCharsets.US_ASCII)));
    }

    @BeforeEach void preparar() throws Exception {
        String codigo=UUID.randomUUID().toString().substring(0,16);
        email=codigo+"@example.org";
        senha=UUID.randomUUID().toString();
        banco.update("INSERT INTO instituicao(nome_instituicao,cnpj_instituicao,email_instituicao,telefone_instituicao) VALUES(?,?,?,?)","Escola JUnit",codigo,email,"0000");
        escola=banco.queryForObject("SELECT id_instituicao FROM instituicao WHERE cnpj_instituicao=?",Integer.class,codigo);
        banco.update("INSERT INTO usuario(nome_usuario,email_usuario,senha_hash) VALUES(?,?,?)","Administrador de teste",email,senhas.encode(senha));
        banco.update("INSERT INTO usuario_instituicao(id_usuario,id_instituicao,id_perfil) SELECT u.id_usuario,?,p.id_perfil FROM usuario u CROSS JOIN perfil p WHERE u.email_usuario=? AND p.nome_perfil='ADMINISTRADOR'",escola,email);
        String resposta=mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(Map.of("emailUsuario",email,"senha",senha,"idInstituicao",escola))))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        token="Bearer "+json.readTree(resposta).get("token").asString();
    }

    @Test void exigeAutenticacao() throws Exception {
        mvc.perform(get("/api/status")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/status").header("Authorization",token)).andExpect(status().isOk());
    }

    @Test void ignoraFrequenciasAindaNaoLancadas() throws Exception {
        mvc.perform(get("/api/relatorios/frequencia").header("Authorization",token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.aulasRegistradas").value(0))
                .andExpect(jsonPath("$.percentualFaltas").isEmpty());
    }

    @Test void persisteAlunoNaInstituicaoAutenticada() throws Exception {
        mvc.perform(post("/api/alunos").header("Authorization",token).contentType(MediaType.APPLICATION_JSON)
                .content("{\"nome\":\"Aluno JUnit\"}")).andExpect(status().isCreated()).andExpect(jsonPath("$.idInstituicao").value(escola));
        assertEquals(1,banco.queryForObject("SELECT COUNT(*) FROM aluno WHERE id_instituicao=?",Integer.class,escola));
    }

    @Test void paginacaoInvalidaRetorna400() throws Exception {
        mvc.perform(get("/api/alunos?size=0").header("Authorization",token)).andExpect(status().isBadRequest());
    }

    @Test void rejeitaCampoObrigatorioAusente() throws Exception {
        mvc.perform(post("/api/alunos").header("Authorization",token).contentType(MediaType.APPLICATION_JSON)
                .content("{}")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.mensagem").exists());
    }

    @Test void credencialRevogadaTemEfeitoImediato() throws Exception {
        banco.update("UPDATE usuario SET ativo=FALSE WHERE email_usuario=?",email);
        mvc.perform(get("/api/status").header("Authorization",token)).andExpect(status().isUnauthorized());
    }
}
