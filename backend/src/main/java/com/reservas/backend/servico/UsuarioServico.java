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
import com.reservas.backend.dto.RequisicaoUsuario;
import com.reservas.backend.excecao.ExcecaoRegraNegocio;

@Service
@Transactional(readOnly = true)
public class UsuarioServico {
    private final UsuarioRepositorio repositorio;
    private final PasswordEncoder codificadorSenha;

    public UsuarioServico(UsuarioRepositorio repositorio, PasswordEncoder codificadorSenha) {
        this.repositorio = repositorio;
        this.codificadorSenha = codificadorSenha;
    }

        public RespostaUsuario buscarPorId(Long id) {
        return paraResposta(buscarUsuario(id));
    }

    // Administrador edita nome, e-mail, departamento e perfil de um usuário
    @Transactional
    public RespostaUsuario atualizar(Long id, RequisicaoUsuario requisicao, String emailDeQuemEdita) {
        Usuario usuario = buscarUsuario(id);

        // A sessão de login guarda o e-mail: mudar o próprio e-mail derrubaria o administrador,
        // e tirar o próprio perfil de administrador poderia deixar o sistema sem nenhum
        if (usuario.getEmail().equals(emailDeQuemEdita)) {
            if (!usuario.getEmail().equals(requisicao.email())) {
                throw new ExcecaoRegraNegocio("Você não pode mudar o seu próprio e-mail");
            }
            if (!requisicao.administrador()) {
                throw new ExcecaoRegraNegocio("Você não pode tirar o seu próprio perfil de administrador");
            }
        }

        if (repositorio.existeComEmailEmOutroUsuario(requisicao.email(), id)) {
            throw new ExcecaoConflito("Já existe uma conta com o e-mail " + requisicao.email());
        }

        usuario.setNome(requisicao.nome());
        usuario.setEmail(requisicao.email());
        usuario.setDepartamento(requisicao.departamento());
        usuario.setAdministrador(requisicao.administrador());
        return paraResposta(usuario);   // a transação grava a alteração, sem save()
    }

    private Usuario buscarUsuario(Long id) {
        return repositorio.findById(id)
            .orElseThrow(() -> new ExcecaoNaoEncontrado("Usuário " + id + " não encontrado"));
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