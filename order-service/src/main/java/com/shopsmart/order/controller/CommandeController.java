package com.shopsmart.order.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.shopsmart.order.dto.CommandeRequest;
import com.shopsmart.order.dto.CommandeResponse;
import com.shopsmart.order.service.CommandeService;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/commandes")
public class CommandeController {

    private final CommandeService service;

    public CommandeController(CommandeService service) {
        this.service = service;
    }

    @GetMapping
    public List<CommandeResponse> lister() {
        return service.lister().stream().map(CommandeResponse::from).toList();
    }

    @GetMapping("/{id}")
    public CommandeResponse trouver(@PathVariable Long id) {
        return CommandeResponse.from(service.trouver(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CommandeResponse creer(@RequestBody CommandeRequest requete) {
        if (requete.produitId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Identifiant produit obligatoire");
        }
        return CommandeResponse.from(service.creer(requete.produitId(), requete.quantite()));
    }
}
