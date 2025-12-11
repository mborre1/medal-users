package es.upm.tfg.medal_users.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.ldap.core.support.LdapContextSource;

@Configuration
public class LdapConfig {

  @Value("${ldap.url}") private String url;
  @Value("${ldap.base}") private String base;
  @Value("${ldap.bindDn}") private String bindDn;
  @Value("${ldap.bindPassword}") private String bindPassword;

  @Bean
  public LdapContextSource contextSource() {
    LdapContextSource src = new LdapContextSource();
    src.setUrl(url);
    src.setBase(base);
    src.setUserDn(bindDn);
    src.setPassword(bindPassword);
    // Si es LDAPS con CA propia y da error de confianza, te digo cómo añadir truststore.
    src.afterPropertiesSet();
    return src;
  }

  @Bean
  public LdapTemplate ldapTemplate(LdapContextSource cs) {
    return new LdapTemplate(cs);
  }
}
