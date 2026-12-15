package com.reservas.backend.controlador;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

// Testa o fluxo HTTP de verdade (filtros do Spring Security incluídos), sem subir servidor
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AutenticacaoControladorTest {

    @Autowired
    private MockMvc mvc;

    private static final String CADASTRO = """
        {"nome": "Ana Teste", "email": "Ana.Teste@Empresa.com", "departamento": "TI", "senha": "senha123"}
        """;

    private void cadastrar() throws Exception {
        mvc.perform(post("/api/autenticacao/cadastro").contentType(MediaType.APPLICATION_JSON).content(CADASTRO))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.email").value("ana.teste@empresa.com"));   // gravado em minúsculas
    }

    // Faz login e devolve a sessão (no navegador, isso seria o cookie JSESSIONID)
    private MockHttpSession entrar(String senha) throws Exception {
        MockHttpSession sessao = new MockHttpSession();
        mvc.perform(post("/api/autenticacao/entrar").session(sessao).contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\": \"ana.teste@empresa.com\", \"senha\": \"" + senha + "\"}"));
        return sessao;
    }

    @Test
    void semLoginAApiResponde401() throws Exception {
        mvc.perform(get("/api/reservas")).andExpect(status().isUnauthorized());
    }

    @Test
    void cadastraEEntra() throws Exception {
        cadastrar();
        MockHttpSession sessao = entrar("senha123");

        mvc.perform(get("/api/autenticacao/eu").session(sessao))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nome").value("Ana Teste"));
        mvc.perform(get("/api/reservas").session(sessao)).andExpect(status().isOk());
    }

    @Test
    void senhaErradaResponde401() throws Exception {
        cadastrar();
        mvc.perform(post("/api/autenticacao/entrar").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\": \"ana.teste@empresa.com\", \"senha\": \"errada123\"}"))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.erro").value("E-mail ou senha inválidos"));
    }

    @Test
    void emailRepetidoResponde409() throws Exception {
        cadastrar();
        mvc.perform(post("/api/autenticacao/cadastro").contentType(MediaType.APPLICATION_JSON).content(CADASTRO))
            .andExpect(status().isConflict());
    }

    @Test
    void sairEncerraASessao() throws Exception {
        cadastrar();
        MockHttpSession sessao = entrar("senha123");

        mvc.perform(post("/api/autenticacao/sair").session(sessao)).andExpect(status().isOk());
        mvc.perform(get("/api/autenticacao/eu").session(sessao)).andExpect(status().isUnauthorized());
    }
}
