package br.ufscar.tes.sgma.config;

import br.ufscar.tes.sgma.dao.IUsuarioDAO;
import java.util.Locale;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class WebSecurityConfig {
  @Bean
  PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  @Bean
  UserDetailsService userDetailsService(IUsuarioDAO usuarios) {
    return email -> {
      var u =
          usuarios
              .findByEmailIgnoreCase(email.strip().toLowerCase(Locale.ROOT))
              .orElseThrow(() -> new UsernameNotFoundException("Credenciais inválidas."));
      return new UsuarioAutenticado(org.hibernate.Hibernate.unproxy(u, br.ufscar.tes.sgma.domain.Usuario.class));
    };
  }

  @Bean
  SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    return http.authorizeHttpRequests(
            auth ->
                auth.requestMatchers("/", "/login", "/cadastro", "/css/**", "/js/**", "/img/**", "/error")
                    .permitAll()
                    .requestMatchers("/clientes", "/clientes/**", "/aeronaves/*/editar")
                    .hasRole("GESTOR")
                    .requestMatchers(HttpMethod.GET, "/solicitacoes/nova")
                    .hasRole("CLIENTE")
                    .requestMatchers(HttpMethod.POST, "/solicitacoes", "/conta/dados",
                        "/solicitacoes/*/complementos/*/responder", "/solicitacoes/*/orcamentos/*/decidir")
                    .hasRole("CLIENTE")
                    .requestMatchers(HttpMethod.POST, "/aeronaves", "/solicitacoes/*/anexo",
                        "/solicitacoes/*/cancelar")
                    .hasAnyRole("CLIENTE", "GESTOR")
                    .requestMatchers(HttpMethod.POST, "/solicitacoes/*/analisar", "/solicitacoes/*/triagem",
                        "/solicitacoes/*/complementos", "/solicitacoes/*/orcamentos",
                        "/solicitacoes/*/orcamentos/*/revisar", "/solicitacoes/*/encaminhar")
                    .hasRole("GESTOR")
                    .requestMatchers(HttpMethod.POST, "/solicitacoes/*/confirmar")
                    .hasRole("RESPONSAVEL")
                    .anyRequest()
                    .authenticated())
        .formLogin(form -> form.loginPage("/login").defaultSuccessUrl("/painel", true).permitAll())
        .logout(logout -> logout.logoutSuccessUrl("/login?logout").permitAll())
        .build();
  }
}
