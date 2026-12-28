package br.com.mge.controller;import br.com.mge.model.*;import br.com.mge.repository.*;import br.com.mge.service.OrderService;import org.springframework.web.bind.annotation.*;import org.springframework.security.crypto.password.PasswordEncoder;import org.springframework.http.HttpStatus;import org.springframework.web.server.ResponseStatusException;import java.time.*;import java.math.*;import java.util.*;
@RestController @RequestMapping("/api/admin") public class AdminController{private final ServiceItemRepository services;private final ServiceOrderRepository orders;private final PartnerRepository partners;private final AppUserRepository users;private final AppSettingRepository settings;private final PasswordEncoder encoder;private final OrderService orderService;public AdminController(ServiceItemRepository s,ServiceOrderRepository o,PartnerRepository p,AppUserRepository u,AppSettingRepository st,PasswordEncoder e,OrderService os){services=s;orders=o;partners=p;users=u;settings=st;encoder=e;orderService=os;}
@GetMapping("/servicos")List<ServiceItem> services(){return services.findAllByOrderByCategoryAscNameAsc();}@PostMapping("/servicos")ServiceItem create(@RequestBody ServiceItem s){s.setId(null);return services.save(s);}@PutMapping("/servicos/{id}")ServiceItem update(@PathVariable Long id,@RequestBody ServiceItem s){ServiceItem x=services.findById(id).orElseThrow();x.setName(s.getName());x.setCategory(s.getCategory());x.setDescription(s.getDescription());x.setPrice(s.getPrice());x.setFixedPrice(s.isFixedPrice());x.setActive(s.isActive());return services.save(x);}
    @GetMapping("/pedidos")
    List<ServiceOrder> orders(
            @RequestParam(required = false) String inicio,
            @RequestParam(required = false) String fim,
            @RequestParam(required = false) String status) {

        LocalDateTime a = inicio == null || inicio.isBlank()
                ? null
                : LocalDate.parse(inicio).atStartOfDay();

        LocalDateTime b = fim == null || fim.isBlank()
                ? null
                : LocalDate.parse(fim).plusDays(1).atStartOfDay();

        return orderService.filtered(a, b, status);
    }
@GetMapping("/resumo")Map<String,Object> summary(){List<ServiceOrder> all=orders.findAll();BigDecimal gross=all.stream().filter(o->!"CANCELADO".equals(o.getStatus())).map(o->o.getGrossAmount()==null?BigDecimal.ZERO:o.getGrossAmount()).reduce(BigDecimal.ZERO,BigDecimal::add);return Map.of("totalPedidos",all.size(),"faturamentoBruto",gross,"comissaoMge",gross.multiply(new BigDecimal("0.20")).setScale(2,RoundingMode.HALF_UP));}
@PatchMapping("/pedidos/{id}/status")ServiceOrder status(@PathVariable Long id,@RequestParam String valor){if(!List.of("PENDENTE","EM_ANDAMENTO","CONCLUIDO","CANCELADO").contains(valor))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Status inválido");ServiceOrder o=orders.findById(id).orElseThrow();o.setStatus(valor);return orders.save(o);}
@GetMapping("/parceiros")List<Partner> partners(){return partners.findAll();}@PatchMapping("/parceiros/{id}")Partner partner(@PathVariable Long id,@RequestParam boolean aprovado,@RequestParam(defaultValue="false")boolean bloqueado){Partner p=partners.findById(id).orElseThrow();p.setApproved(aprovado);p.setBlocked(bloqueado);return partners.save(p);}
@GetMapping("/config")Map<String,String> config(){return Map.of("pix",settings.findById("pix").map(AppSetting::getSettingValue).orElse(""));}@PutMapping("/config")Map<String,String> config(@RequestBody Map<String,String> body){settings.save(AppSetting.builder().settingKey("pix").settingValue(body.getOrDefault("pix","")).build());return config();}
@PostMapping("/senha")Map<String,String> password(@RequestBody Map<String,String>b,java.security.Principal principal){AppUser u=users.findByUsername(principal.getName()).orElseThrow();if(!encoder.matches(b.get("atual"),u.getPassword()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Senha atual incorreta");if(b.getOrDefault("nova","").length()<8)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"A nova senha deve ter ao menos 8 caracteres");u.setPassword(encoder.encode(b.get("nova")));users.save(u);return Map.of("mensagem","Senha alterada");}}
