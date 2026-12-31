package com.raphael.subscriptionplan;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/assinaturas")
public class AssinaturaController {

    public record NovaAssinatura(String email) {
    }

    private final AssinaturaRepository assinaturas;

    public AssinaturaController(AssinaturaRepository assinaturas) {
        this.assinaturas = assinaturas;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Assinatura criar(@RequestBody NovaAssinatura nova) {
        if (nova.email() == null || nova.email().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "email é obrigatório");
        }
        return assinaturas.save(new Assinatura(nova.email()));
    }

    @GetMapping("/{id}")
    public Assinatura buscar(@PathVariable Long id) {
        return assinaturas.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
