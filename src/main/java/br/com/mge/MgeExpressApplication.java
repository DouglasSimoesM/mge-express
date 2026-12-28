package br.com.mge;
import br.com.mge.model.*;import br.com.mge.repository.*;import org.springframework.boot.*;import org.springframework.boot.autoconfigure.SpringBootApplication;import org.springframework.context.annotation.Bean;import org.springframework.security.crypto.password.PasswordEncoder;import java.math.BigDecimal;
@SpringBootApplication public class MgeExpressApplication {
 public static void main(String[] args){SpringApplication.run(MgeExpressApplication.class,args);}
 @Bean CommandLineRunner seed(ServiceItemRepository services,AppUserRepository users,PasswordEncoder encoder){return args->{
  if(users.findByUsername("admin").isEmpty()) users.save(AppUser.builder().username("admin").password(encoder.encode(System.getenv().getOrDefault("MGE_ADMIN_PASSWORD","mge2026"))).role("ADMIN").build());
  if(services.count()==0){String[][] data={{"Elétrica residencial","Troca de tomada","Tomadas, interruptores e pequenos reparos", "120"},{"Elétrica residencial","Instalação de chuveiro","Instalação ou substituição de chuveiro", "150"},{"Elétrica residencial","Disjuntor","Diagnóstico e troca de disjuntores", "160"},{"Instalação de câmeras","Instalação CFTV","Instalação e configuração de câmeras", "Sob orçamento"},{"Alarmes","Instalação de alarme","Instalação e configuração", "Sob orçamento"},{"Motores de portão","Manutenção de portão","Manutenção e automação", "Sob orçamento"},{"Automação residencial","Casa inteligente","Automação residencial e Wi-Fi", "Sob orçamento"}};
  for(String[] d:data){boolean quote=d[3].equals("Sob orçamento");services.save(ServiceItem.builder().category(d[0]).name(d[1]).description(d[2]).fixedPrice(!quote).price(quote?null:new BigDecimal(d[3])).active(true).build());}}
 };}
}
