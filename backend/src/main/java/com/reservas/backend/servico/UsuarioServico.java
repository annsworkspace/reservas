package com.reservas.backend.servico;

import com.reservas.backend.dto.RequisicaoCadastro;
import com.reservas.backend.dto.RespostaUsuario;
import com.reservas.backend.entidade.Usuario;
import com.reservas.backend.excecao.ExcecaoConflito;
import com.reservas.backend.excecao.ExcecaoNaoEncontrado;
import com.reservas.backend.repositorio.UsuarioRepositorio;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class UsuarioServico {
    private final UsuarioRepositorio repositorio;
    private final PasswordEncoder codificadorSenha;

    public UsuarioServico(UsuarioRepositorio repositorio, PasswordEncoder codificadorSenha) {
        this.repositorio = repositorio;
        this.codificadorSenha = codificadorSenha;
    }

    public List<RespostaUsuario> listar() {
        return repositorio.listarOrdenadosPorNome().stream().map(this::paraResposta).toList();
    }

    @Transactional
    public RespostaUsuario cadastrar(RequisicaoCadastro requisicao) {
        if (repositorio.existeComEmail(requisicao.email())) {
            throw new ExcecaoConflito("Já existe uma conta com o e-mail " + requisicao.email());
        }
        // encode() gera o hash BCrypt; a senha em texto puro não é gravada em lugar nenhum
        Usuario usuario = new Usuario(requisicao.nome(), requisicao.email(), requisicao.departamento(),
            codificadorSenha.encode(requisicao.senha()));
        return paraResposta(repositorio.save(usuario));
    }

    public RespostaUsuario buscarPorEmail(String email) {
        return repositorio.buscarPorEmail(email)
            .map(this::paraResposta)
            .orElseThrow(() -> new ExcecaoNaoEncontrado("Usuário " + email + " não encontrado"));
    }

    private RespostaUsuario paraResposta(Usuario u) {
        return new RespostaUsuario(u.getId(), u.getNome(), u.getEmail(), u.getDepartamento(), u.isAdministrador());
    }
}