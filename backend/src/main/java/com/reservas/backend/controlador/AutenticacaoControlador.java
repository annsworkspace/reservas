package com.reservas.backend.controlador;

import com.reservas.backend.dto.RequisicaoCadastro;
import com.reservas.backend.dto.RequisicaoLogin;
import com.reservas.backend.dto.RespostaUsuario;
import com.reservas.backend.servico.UsuarioServico;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// Criar conta, entrar e "quem sou eu". O sair (POST /api/autenticacao/sair) fica na ConfiguracaoSeguranca
@RestController
@RequestMapping("/api/autenticacao")
public class AutenticacaoControlador {
    private final UsuarioServico usuarioServico;
    private final AuthenticationManager gerenciadorAutenticacao;
    // Guarda quem fez login dentro da sessão HTTP (é isso que o cookie JSESSIONID aponta)
    private final SecurityContextRepository repositorioContexto = new HttpSessionSecurityContextRepository();

    public AutenticacaoControlador(UsuarioServico usuarioServico, AuthenticationManager gerenciadorAutenticacao) {
        this.usuarioServico = usuarioServico;
        this.gerenciadorAutenticacao = gerenciadorAutenticacao;
    }

    @PostMapping("/cadastro")
    @ResponseStatus(HttpStatus.CREATED)
    public RespostaUsuario cadastrar(@Valid @RequestBody RequisicaoCadastro requisicao) {
        return usuarioServico.cadastrar(requisicao);
    }

    @PostMapping("/entrar")
    public RespostaUsuario entrar(@Valid @RequestBody RequisicaoLogin requisicao,
                                  HttpServletRequest request, HttpServletResponse response) {
        // Senha errada ou e-mail inexistente: lança BadCredentialsException (vira 401 no TratadorGlobalExcecoes)
        Authentication autenticacao = gerenciadorAutenticacao.authenticate(
            UsernamePasswordAuthenticationToken.unauthenticated(requisicao.email(), requisicao.senha()));

        SecurityContext contexto = SecurityContextHolder.createEmptyContext();
        contexto.setAuthentication(autenticacao);
        SecurityContextHolder.setContext(contexto);
        repositorioContexto.saveContext(contexto, request, response);

        return usuarioServico.buscarPorEmail(autenticacao.getName());
    }

    // Usado pelo Angular ao abrir o app: "ainda estou logado? quem sou eu?"
    @GetMapping("/eu")
    public RespostaUsuario eu(Authentication autenticacao) {
        return usuarioServico.buscarPorEmail(autenticacao.getName());
    }
}