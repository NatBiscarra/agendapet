package edu.ifrs.cadastro.seguranca;

import io.quarkus.elytron.security.common.BcryptUtil;
import io.quarkus.logging.Log;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.transaction.Transactional;

//cria os usuarios p/ demostrançao quando a aplicaçao sobe
@ApplicationScoped
public class UsuariosIniciais {

    @Transactional
    void aoIniciar(@Observes StartupEvent evento) {
        if (Usuario.count() > 0) {
            return;
        }
        criar("admin", "admin123", Perfis.ADMIN);
        criar("recepcao", "recepcao123", Perfis.RECEPCAO);
        Log.info("Usuários de demonstração criados: admin/admin123 e recepcao/recepcao123");
    }

    private static void criar(String login, String senha, String perfil) {
        Usuario u = new Usuario();
        u.login = login;
        u.senhaHash = BcryptUtil.bcryptHash(senha);
        u.perfil = perfil;
        u.persist();
    }
}
