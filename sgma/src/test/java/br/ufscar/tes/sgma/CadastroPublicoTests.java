package br.ufscar.tes.sgma;

import br.ufscar.tes.sgma.dao.*;
import br.ufscar.tes.sgma.domain.Cliente;
import java.util.UUID;
import org.springframework.boot.CommandLineRunner;
import org.springframework.mock.web.MockHttpSession;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.security.crypto.password.PasswordEncoder;
import static org.junit.jupiter.api.Assertions.*;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CadastroPublicoTests {
  @Autowired MockMvc mvc;
  @Autowired IUsuarioDAO usuarios;
  @Autowired PasswordEncoder encoder;
  @Autowired CommandLineRunner contasIniciais;

  private MockHttpServletRequestBuilder cadastro(String email, String documento) {
    return post("/cadastro").param("nome", "Cliente público").param("email", email)
        .param("documento", documento).param("telefone", "")
        .param("senha", "Cadastro123!").param("confirmacaoSenha", "Cadastro123!");
  }

  @Test void paginasPublicasEPainelProtegido() throws Exception {
    mvc.perform(get("/")).andExpect(status().isOk()).andExpect(view().name("inicio"))
        .andExpect(content().string(containsString("Como funciona")));
    mvc.perform(get("/login")).andExpect(status().isOk()).andExpect(content().string(containsString("Cadastrar-se")));
    mvc.perform(get("/cadastro")).andExpect(status().isOk());
    mvc.perform(get("/painel")).andExpect(redirectedUrl("/login"));
    mvc.perform(get("/solicitacoes")).andExpect(redirectedUrl("/login"));
  }

  @Test void cadastroCriaApenasClienteEPermiteLogin() throws Exception {
    String chave=UUID.randomUUID().toString();
    String email=chave+"@publico.test";
    mvc.perform(cadastro(email, chave.substring(0,20)).with(csrf())
        .param("perfil","GESTOR").param("ativo","false").param("id","1"))
        .andExpect(redirectedUrl("/login")).andExpect(flash().attributeExists("sucesso"));
    var u=usuarios.findByEmailIgnoreCase(email).orElseThrow();
    assertInstanceOf(Cliente.class,u);assertEquals("CLIENTE",u.getPerfil());assertTrue(u.isAtivo());
    assertTrue(encoder.matches("Cadastro123!",u.getSenhaHash()));
    var session=(org.springframework.mock.web.MockHttpSession)mvc.perform(post("/login").with(csrf())
        .param("username",email).param("password","Cadastro123!"))
        .andExpect(redirectedUrl("/painel")).andReturn().getRequest().getSession(false);
    mvc.perform(get("/painel").session(session)).andExpect(status().isOk()).andExpect(model().attribute("total",0L));
    mvc.perform(get("/clientes").session(session)).andExpect(status().isForbidden());
  }

  @Test void cadastroValidaConfirmacaoDadosDuplicidadeECsrf() throws Exception {
    String chave=UUID.randomUUID().toString().substring(0,12);String email=chave+"@publico.test";
    mvc.perform(cadastro(email,chave)).andExpect(status().isForbidden());
    mvc.perform(post("/cadastro").with(csrf()).param("nome","Cliente").param("email",email)
        .param("documento",chave).param("senha","Cadastro123!").param("confirmacaoSenha","Diferente123!"))
        .andExpect(status().isOk()).andExpect(model().attributeHasErrors("form"))
        .andExpect(content().string(containsString("As senhas não coincidem.")))
        .andExpect(content().string(not(containsString("value=\"Cadastro123!\""))));
    assertTrue(usuarios.findByEmailIgnoreCase(email).isEmpty());
    mvc.perform(post("/cadastro").with(csrf()).param("nome"," ").param("email","invalido")
        .param("documento","").param("senha","123").param("confirmacaoSenha","123"))
        .andExpect(model().attributeHasErrors("form"));
    mvc.perform(cadastro(email,chave).with(csrf())).andExpect(redirectedUrl("/login"));
    mvc.perform(cadastro(email.toUpperCase(),chave+"B").with(csrf()))
        .andExpect(model().attributeHasErrors("form")).andExpect(content().string(containsString("E-mail já cadastrado.")));
    mvc.perform(cadastro("outro-"+email,chave).with(csrf()))
        .andExpect(model().attributeHasErrors("form")).andExpect(content().string(containsString("Documento já cadastrado.")));
  }

  @Test void trocaIdiomaEUsaAPreferenciaEmOutrasPaginasEValidacoes() throws Exception {
    var session = (MockHttpSession) mvc.perform(get("/?lang=en"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("lang=\"en\"")))
        .andExpect(content().string(containsString("class=\"seletor-idioma\"")))
        .andExpect(content().string(containsString("Create my account")))
        .andExpect(content().string(containsString("Accessibility options")))
        .andReturn().getRequest().getSession(false);
    assertNotNull(session);
    mvc.perform(get("/cadastro").session(session).param("lang", "es"))
        .andExpect(content().string(containsString("Create a customer account")));
    mvc.perform(post("/cadastro").session(session).with(csrf()).param("nome", ""))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Name: complete this field.")));
    mvc.perform(post("/cadastro").session(session).with(csrf())
            .param("nome", "Cliente").param("email", "idioma@publico.test")
            .param("documento", "IDIOMA-TESTE").param("senha", "Cadastro123!")
            .param("confirmacaoSenha", "senhaDiferente"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("The passwords do not match.")));
    mvc.perform(get("/login").session(session).param("lang", "pt-BR"))
        .andExpect(content().string(containsString("lang=\"pt-BR\"")))
        .andExpect(content().string(containsString("Entrar no SGMA")))
        .andExpect(content().string(containsString("vlibras-plugin.js")));
  }

  @Test void somenteAdministradorCadastraGestoresEResponsaveis() throws Exception {
    var admin = (MockHttpSession) mvc.perform(post("/login").with(csrf())
            .param("username", "admin@sgma.com.br").param("password", "Admin123!"))
        .andExpect(redirectedUrl("/painel")).andReturn().getRequest().getSession(false);
    assertNotNull(admin);
    mvc.perform(get("/painel").session(admin)).andExpect(status().isOk())
        .andExpect(content().string(containsString("Panorama administrativo")))
        .andExpect(content().string(containsString("Solicitações por situação")))
        .andExpect(model().attributeExists("clientesTotal", "usuariosTotal", "totaisPorSituacao"));
    mvc.perform(get("/aeronaves").session(admin)).andExpect(status().isOk())
        .andExpect(content().string(containsString("DEMO-109")));
    mvc.perform(get("/solicitacoes").session(admin).param("situacao", "CONCLUIDA"))
        .andExpect(status().isOk()).andExpect(content().string(containsString("DEMO-109")));
    mvc.perform(get("/clientes").session(admin)).andExpect(status().isOk())
        .andExpect(content().string(containsString("Laura Nogueira Tavares")));
    mvc.perform(get("/usuarios").session(admin).param("lang", "en"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("View accounts across all roles")))
        .andExpect(content().string(containsString("laura.tavares@sgma.com.br")))
        .andExpect(content().string(containsString("admin@sgma.com.br")))
        .andExpect(content().string(containsString("class=\"seletor-idioma\"")));

    mvc.perform(get("/usuarios")).andExpect(redirectedUrl("/login"));
    for (String[] conta : new String[][]{
        {"operador@sgma.com.br", "Gestor123!"}, {"cliente@sgma.com.br", "Cliente123!"}}) {
      var sessao = (MockHttpSession) mvc.perform(post("/login").with(csrf())
              .param("username", conta[0]).param("password", conta[1]))
          .andExpect(redirectedUrl("/painel")).andReturn().getRequest().getSession(false);
      mvc.perform(get("/usuarios").session(sessao)).andExpect(status().isForbidden());
      mvc.perform(post("/usuarios").session(sessao).with(csrf()).param("perfil", "GESTOR"))
          .andExpect(status().isForbidden());
    }

    String chave = UUID.randomUUID().toString();
    for (String perfil : new String[]{"GESTOR", "RESPONSAVEL"}) {
      String email = perfil.toLowerCase(java.util.Locale.ROOT) + "." + chave + "@sgma.com.br";
      mvc.perform(post("/usuarios").session(admin).with(csrf())
              .param("nome", "Operador de teste").param("email", email)
              .param("perfil", perfil).param("senha", "Temporaria123!"))
          .andExpect(redirectedUrl("/usuarios"));
      var conta = usuarios.findByEmailIgnoreCase(email).orElseThrow();
      assertEquals(perfil, conta.getPerfil());
      assertTrue(encoder.matches("Temporaria123!", conta.getSenhaHash()));
      mvc.perform(post("/login").with(csrf()).param("username", email).param("password", "Temporaria123!"))
          .andExpect(redirectedUrl("/painel"));
      String edicao = "/usuarios/" + conta.getId() + "/editar";
      mvc.perform(get(edicao).session(admin)).andExpect(status().isOk())
          .andExpect(content().string(containsString(email)));
      mvc.perform(post(edicao).session(admin).with(csrf()).param("nome", "Conta revisada")
              .param("email", email).param("senha", "Alterada123!")
              .param("perfil", "ADMIN"))
          .andExpect(redirectedUrl("/usuarios"));
      var revisada = usuarios.findByEmailIgnoreCase(email).orElseThrow();
      assertFalse(revisada.isAtivo());
      assertEquals(perfil, revisada.getPerfil());
      assertTrue(encoder.matches("Alterada123!", revisada.getSenhaHash()));
    }
    mvc.perform(post("/usuarios").session(admin).with(csrf()).param("nome", "Outra conta")
            .param("email", "outro-admin@sgma.com.br").param("perfil", "ADMIN").param("senha", "Temporaria123!"))
        .andExpect(status().isOk()).andExpect(model().attributeHasFieldErrors("form", "perfil"));
    assertTrue(usuarios.findByEmailIgnoreCase("outro-admin@sgma.com.br").isEmpty());
    long idAdmin = usuarios.findByEmailIgnoreCase("admin@sgma.com.br").orElseThrow().getId();
    mvc.perform(post("/usuarios/" + idAdmin + "/editar").session(admin).with(csrf())
            .param("nome", "Administrador").param("email", "admin@sgma.com.br"))
        .andExpect(status().isForbidden());
  }

  @Test void cargaInicialPreservaExemplosAoExecutarNovamente() throws Exception {
    var session = (MockHttpSession) mvc.perform(post("/login").with(csrf())
            .param("username", "cliente@sgma.com.br").param("password", "Cliente123!"))
        .andExpect(redirectedUrl("/painel")).andReturn().getRequest().getSession(false);
    mvc.perform(get("/painel").session(session)).andExpect(model().attribute("total", 5L));
    var laura = usuarios.findByEmailIgnoreCase("laura.tavares@sgma.com.br").orElseThrow();
    String senhaAntes = laura.getSenhaHash();
    laura.atualizarDados(laura.getNome(), "laura.tavares@sgma.invalid", laura.isAtivo());
    usuarios.save(laura);
    contasIniciais.run();
    var migrada = usuarios.findByEmailIgnoreCase("laura.tavares@sgma.com.br").orElseThrow();
    assertEquals(laura.getId(), migrada.getId());
    assertEquals(senhaAntes, migrada.getSenhaHash());
    mvc.perform(get("/painel").session(session).param("lang", "en"))
        .andExpect(model().attribute("total", 5L))
        .andExpect(model().attribute("aeronavesTotal", 6))
        .andExpect(content().string(containsString("Awaiting information")))
        .andExpect(content().string(containsString("Quote sent")))
        .andExpect(content().string(containsString("Inspection")));
    var gestor = (MockHttpSession) mvc.perform(post("/login").with(csrf())
            .param("username", "operador@sgma.com.br").param("password", "Gestor123!"))
        .andExpect(redirectedUrl("/painel")).andReturn().getRequest().getSession(false);
    mvc.perform(get("/clientes").session(gestor))
        .andExpect(content().string(containsString("Laura Nogueira Tavares")))
        .andExpect(content().string(containsString("DOC-DEMO-0001")));
    mvc.perform(get("/solicitacoes").session(gestor).param("situacao", "CONCLUIDA"))
        .andExpect(content().string(containsString("DEMO-109")));
  }
}
