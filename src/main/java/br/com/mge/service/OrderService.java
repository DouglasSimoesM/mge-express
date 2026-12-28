package br.com.mge.service;
import br.com.mge.model.*;
import br.com.mge.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.*;
import java.time.*;
import java.math.*;
import java.util.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.domain.Sort;

@Service public class OrderService{
    private final ServiceOrderRepository orders;
    private final ServiceItemRepository services;
    private final PartnerRepository partners;
    private final Path upload=Paths.get("./uploads").toAbsolutePath().normalize();
    public OrderService(ServiceOrderRepository o,ServiceItemRepository s,PartnerRepository p){orders=o;services=s;partners=p;}

@Transactional public ServiceOrder create(
        String name,String phone,String address,String desired,String desc,Long
                serviceId,Long partnerId,MultipartFile photo)throws Exception{ServiceItem item=services.findById(serviceId).filter(ServiceItem::isActive).orElseThrow(()->new IllegalArgumentException("Serviço inválido"));String path=null;if(photo!=null&&!photo.isEmpty()){if(photo.getSize()>10L*1024*1024)throw new IllegalArgumentException("Foto excede 10 MB");String type=photo.getContentType();if(type==null||!List.of("image/jpeg","image/png","image/webp").contains(type))throw new IllegalArgumentException("Formato de foto inválido (use JPG, PNG ou WEBP)");Files.createDirectories(upload);String file=UUID.randomUUID()+ (type.equals("image/png")?".png":type.equals("image/webp")?".webp":".jpg");Files.copy(photo.getInputStream(),upload.resolve(file),StandardCopyOption.REPLACE_EXISTING);path="/uploads/"+file;}
Partner partner=null;if(partnerId!=null)partner=partners.findById(partnerId).filter(p->p.isApproved()&&!p.isBlocked()).orElseThrow(()->new IllegalArgumentException("Profissional indisponível"));return orders.save(ServiceOrder.builder().customerName(name).whatsapp(phone).address(address).desiredAt(LocalDateTime.parse(desired)).description(desc).photoPath(path).status("PENDENTE").grossAmount(item.isFixedPrice()?item.getPrice():BigDecimal.ZERO).mgeCommission(BigDecimal.ZERO).partnerAmount(BigDecimal.ZERO).serviceId(serviceId).partnerId(partner==null?null:partner.getId()).createdAt(LocalDateTime.now()).build());}
@Transactional public ServiceOrder accept(Long id,Long partnerId){
        ServiceOrder o=orders.findById(id).orElseThrow();
        Partner p=partners.findById(partnerId).filter(x->x.isApproved()&&!x.isBlocked()).orElseThrow();
        if(o.getPartnerId()!=null&&!o.getPartnerId().equals(partnerId))throw new IllegalArgumentException("Chamado já direcionado");
        o.setPartnerId(partnerId);o.setStatus("EM_ANDAMENTO");BigDecimal gross=o.getGrossAmount()==null?BigDecimal.ZERO:o.getGrossAmount();
        o.setMgeCommission(gross.multiply(new BigDecimal("0.20")).setScale(2,RoundingMode.HALF_UP));
        o.setPartnerAmount(gross.multiply(new BigDecimal("0.80")).setScale(2,RoundingMode.HALF_UP));

        return orders.save(o);}

    public List<ServiceOrder> filtered(
            LocalDateTime start,
            LocalDateTime end,
            String status) {

        Specification<ServiceOrder> spec = (root, query, cb) -> cb.conjunction();

        if (start != null) {
            spec = spec.and((root, query, cb) ->
                    cb.greaterThanOrEqualTo(root.get("createdAt"), start));
        }

        if (end != null) {
            spec = spec.and((root, query, cb) ->
                    cb.lessThanOrEqualTo(root.get("createdAt"), end));
        }

        if (status != null && !status.isBlank()
                && !status.equalsIgnoreCase("TODOS")) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("status"), status));
        }

        return orders.findAll(
                spec,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );
    }}
