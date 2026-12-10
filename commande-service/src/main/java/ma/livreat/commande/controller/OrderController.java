package ma.livreat.commande.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import ma.livreat.commande.dto.OrderRequest;
import ma.livreat.commande.dto.OrderResponse;
import ma.livreat.commande.dto.StatusUpdateRequest;
import ma.livreat.commande.model.OrderStatus;
import ma.livreat.commande.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Ressource REST « commandes ».
 */
@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // GET /api/v1/orders?status=ACCEPTED -> 200
    @GetMapping
    public List<OrderResponse> findAll(@RequestParam(required = false) OrderStatus status) {
        return orderService.findAll(status);
    }

    // GET /api/v1/orders/{id} -> 200 ou 404
    @GetMapping("/{id}")
    public OrderResponse findById(@PathVariable Long id) {
        return orderService.findById(id);
    }

    // POST /api/v1/orders -> 201 + Location, ou 400
    // L'en-tête Idempotency-Key est facultatif : avec la même clé, une seule commande est créée.
    @Operation(summary = "Valide une nouvelle commande, en vérifiant chaque plat auprès du Catalogue")
    @ApiResponse(responseCode = "201", description = "Commande créée, avec l'estimation de livraison si Livraison répond")
    @ApiResponse(responseCode = "400", description = "Requête invalide : champ manquant ou mal formé")
    @ApiResponse(responseCode = "422", description = "Plat inexistant dans ce restaurant, ou indisponible")
    @ApiResponse(responseCode = "503", description = "Catalogue indisponible : la commande ne peut pas être vérifiée")
    @PostMapping
    public ResponseEntity<OrderResponse> create(
            @RequestHeader(name = "Idempotency-Key", required = false) String idempotencyKey,
            @Valid @RequestBody OrderRequest request) {
        OrderResponse created = orderService.create(request, idempotencyKey);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    // PUT /api/v1/orders/{id}/status -> 200, 400, 404 ou 409
    // Le statut est traité comme une sous-ressource que l'on remplace : l'opération est idempotente.
    @PutMapping("/{id}/status")
    public OrderResponse updateStatus(@PathVariable Long id,
                                      @Valid @RequestBody StatusUpdateRequest request) {
        return orderService.updateStatus(id, request.status());
    }
}