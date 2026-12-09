package br.ufscar.tes.sgma.config;

import java.util.Locale;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;
import org.springframework.web.servlet.i18n.SessionLocaleResolver;

@Configuration
public class IdiomaConfig implements WebMvcConfigurer {
  @Bean
  SessionLocaleResolver localeResolver() {
    var resolver = new SessionLocaleResolver();
    resolver.setDefaultLocale(Locale.forLanguageTag("pt-BR"));
    return resolver;
  }

  @Override
  public void addInterceptors(InterceptorRegistry registry) {
    var idioma = new LocaleChangeInterceptor() {
      @Override
      protected Locale parseLocaleValue(String valor) {
        return switch (valor) {
          case "pt-BR" -> Locale.forLanguageTag("pt-BR");
          case "en" -> Locale.ENGLISH;
          default -> throw new IllegalArgumentException("Idioma indisponível.");
        };
      }
    };
    idioma.setParamName("lang");
    idioma.setHttpMethods("GET");
    idioma.setIgnoreInvalidLocale(true);
    registry.addInterceptor(idioma);
  }
}
