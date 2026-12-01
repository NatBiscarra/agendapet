package edu.ifrs.cadastro.seguranca;

import java.time.Duration;
import java.util.Set;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import edu.ifrs.cadastro.payload.LoginRequest;
import edu.ifrs.cadastro.payload.TokenResponse;
import io.quarkus.elytron.security.common.BcryptUtil;
import io.quarkus.logging.Log;
import io.smallrye.jwt.build.Jwt;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import jakarta.ws.rs.NotAuthorizedException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;

/**troca login/senha por um token jwt */
@Path("/api/auth")
public class AuthResource {

    @ConfigProperty(name = "mp.jwt.verify.issuer")
    String issuer;

    @ConfigProperty(name = "agendapet.jwt.duracao", defaultValue = "PT1H")
    Duration duracao;
    
    @POST
    @Path("/login")
    @PermitAll
    public TokenResponse login(@Valid LoginRequest req) {
        Usuario usuario = Usuario.find("login", req.login()).firstResult();
        if (usuario == null || !BcryptUtil.matches(req.senha(), usuario.senhaHash)) {
            Log.warnf("Tentativa de login inválida para '%s'", req.login());            
            throw new NotAuthorizedException("Login ou senha inválidos", "Bearer");
        }
        String token = Jwt.issuer(issuer)
                .upn(usuario.login)          // "dono" do token
                .groups(Set.of(usuario.perfil)) // perfis -> usados por @RolesAllowed
                .expiresIn(duracao)
                .sign();
        Log.infof("Login de '%s' (%s)", usuario.login, usuario.perfil);
        return new TokenResponse(token, duracao.toSeconds());
    }
}
