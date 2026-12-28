package br.com.mge.controller;

import br.com.mge.dto.OrderCreatedResponse;
import br.com.mge.model.Partner;
import br.com.mge.model.ServiceItem;
import br.com.mge.model.ServiceOrder;
import br.com.mge.repository.PartnerRepository;
import br.com.mge.repository.ServiceItemRepository;
import br.com.mge.repository.ServiceOrderRepository;
import br.com.mge.service.OrderService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api")
public class PublicController {

    private final ServiceItemRepository services;
    private final PartnerRepository partners;
    private final ServiceOrderRepository orders;
    private final OrderService orderService;

    public PublicController(ServiceItemRepository services,
                            PartnerRepository partners,
                            ServiceOrderRepository orders,
                            OrderService orderService) {
        this.services = services;
        this.partners = partners;
        this.orders = orders;
        this.orderService = orderService;
    }

    @GetMapping("/servicos")
    public List<ServiceItem> services() {
        return services.findByActiveTrueOrderByCategoryAscNameAsc();
    }

    @GetMapping("/parceiros/aprovados")
    public List<Partner> partners() {
        return partners.findByApprovedTrueAndBlockedFalse();
    }

    @PostMapping(value = "/pedidos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public OrderCreatedResponse createOrder(
            @RequestParam String nome,
            @RequestParam String whatsapp,
            @RequestParam String endereco,
            @RequestParam String dataHora,
            @RequestParam String descricao,
            @RequestParam Long servicoId,
            @RequestParam(required = false) Long profissionalId,
            @RequestPart(name = "foto", required = false) MultipartFile foto) throws Exception {

        ServiceOrder saved = orderService.create(
                nome, whatsapp, endereco, dataHora, descricao,
                servicoId, profissionalId, foto
        );

        ServiceItem service = services.findById(saved.getServiceId())
                .orElseThrow(() -> new IllegalStateException("O serviço do pedido não foi encontrado."));

        return new OrderCreatedResponse(
                saved.getId(),
                saved.getCustomerName(),
                saved.getWhatsapp(),
                saved.getAddress(),
                saved.getDesiredAt(),
                saved.getDescription(),
                saved.getPhotoPath(),
                saved.getStatus(),
                saved.getGrossAmount(),
                saved.getServiceId(),
                service.getName(),
                service.isFixedPrice(),
                saved.getPartnerId(),
                saved.getCreatedAt()
        );
    }

    @PostMapping("/parceiros/cadastro")
    public Partner registerPartner(@RequestBody Partner partner) {
        partner.setId(null);
        partner.setApproved(false);
        partner.setBlocked(false);
        return partners.save(partner);
    }
}
