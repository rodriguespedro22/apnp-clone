package br.edu.ifsul.apnp.service;

import br.edu.ifsul.apnp.dto.usuario.UsuarioRequest;
import br.edu.ifsul.apnp.dto.usuario.UsuarioResponse;
import br.edu.ifsul.apnp.entity.Matricula;
import br.edu.ifsul.apnp.entity.Usuario;
import br.edu.ifsul.apnp.entity.enums.PapelCurso;
import br.edu.ifsul.apnp.entity.enums.PapelGlobal;
import br.edu.ifsul.apnp.exception.DadosInvalidosException;
import br.edu.ifsul.apnp.exception.RecursoNaoEncontradoException;
import br.edu.ifsul.apnp.exception.RegraDeNegocioException;
import br.edu.ifsul.apnp.repository.EnvioRepository;
import br.edu.ifsul.apnp.repository.MatriculaRepository;
import br.edu.ifsul.apnp.repository.UsuarioRepository;
import jakarta.persistence.EntityManager;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class UsuarioService {

    private final UsuarioRepository usuarios;
    private final MatriculaRepository matriculas;
    private final EnvioRepository envios;
    private final PasswordEncoder encoder;
    private final EntityManager em;

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar(String busca) {
        String termo = busca == null ? "" : busca.trim().toLowerCase(Locale.ROOT);
        return usuarios.findAll().stream()
                .filter(u -> termo.isEmpty()
                        || u.nomeCompleto().toLowerCase(Locale.ROOT).contains(termo)
                        || u.getEmail().toLowerCase(Locale.ROOT).contains(termo)
                        || u.getUsername().toLowerCase(Locale.ROOT).contains(termo))
                .sorted(Comparator.comparing(Usuario::getNome).thenComparing(Usuario::getSobrenome))
                .map(UsuarioResponse::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscar(Long id) {
        return UsuarioResponse.de(entidade(id));
    }

    public UsuarioResponse criar(UsuarioRequest r) {
        if (r.senha() == null || r.senha().length() < 6) {
            throw new DadosInvalidosException("senha", "A senha deve ter pelo menos 6 caracteres");
        }
        if (usuarios.existsByUsername(r.username())) {
            throw new RegraDeNegocioException("Este nome de usuário já existe, escolha outro");
        }
        if (usuarios.existsByEmail(r.email())) {
            throw new RegraDeNegocioException("Este endereço de email já está registrado");
        }
        Usuario u = new Usuario();
        preencher(u, r);
        u.setSenhaHash(encoder.encode(r.senha()));
        return UsuarioResponse.de(usuarios.save(u));
    }

    public UsuarioResponse atualizar(Long id, UsuarioRequest r) {
        Usuario u = entidade(id);
        if (usuarios.existsByUsernameAndIdNot(r.username(), id)) {
            throw new RegraDeNegocioException("Este nome de usuário já existe, escolha outro");
        }
        if (usuarios.existsByEmailAndIdNot(r.email(), id)) {
            throw new RegraDeNegocioException("Este endereço de email já está registrado");
        }
        preencher(u, r);
        if (r.senha() != null && !r.senha().isBlank()) {
            if (r.senha().length() < 6) {
                throw new DadosInvalidosException("senha", "A senha deve ter pelo menos 6 caracteres");
            }
            u.setSenhaHash(encoder.encode(r.senha()));
        }
        return UsuarioResponse.de(u);
    }

    public void excluir(Long id) {
        Usuario u = entidade(id);
        if (envios.existsByAlunoIdAndNotaIsNotNull(id)) {
            throw new RegraDeNegocioException("Usuário possui envios avaliados e não pode ser excluído");
        }
        for (Matricula m : matriculas.findByUsuarioIdAndPapel(id, PapelCurso.PROFESSOR)) {
            if (matriculas.countByCursoIdAndPapel(m.getCurso().getId(), PapelCurso.PROFESSOR) <= 1) {
                throw new RegraDeNegocioException(
                        "Usuário é o único professor do curso " + m.getCurso().getNomeCompleto());
            }
        }
        // Referências opcionais deixam de apontar para o usuário antes da exclusão.
        em.createQuery("update Envio e set e.avaliadoPor = null where e.avaliadoPor.id = :id")
                .setParameter("id", id).executeUpdate();
        em.createQuery("update ArquivoArmazenado a set a.enviadoPor = null where a.enviadoPor.id = :id")
                .setParameter("id", id).executeUpdate();
        em.createQuery("delete from RespostaForum r where r.autor.id = :id").setParameter("id", id).executeUpdate();
        usuarios.delete(u);
    }

    @Transactional(readOnly = true)
    public Usuario entidade(Long id) {
        return usuarios.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado"));
    }

    private void preencher(Usuario u, UsuarioRequest r) {
        u.setUsername(r.username().trim());
        u.setEmail(r.email().trim());
        u.setNome(r.nome().trim());
        u.setSobrenome(r.sobrenome().trim());
        u.setCidade(r.cidade());
        u.setPapelGlobal(r.papelGlobal() == null ? PapelGlobal.USUARIO : r.papelGlobal());
        u.setAtivo(r.ativo() == null || r.ativo());
    }
}
