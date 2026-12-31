package com.raphael.subscriptionplan;

/** Aviso enviado pelo gateway. O id identifica o aviso e se repete quando ele é reenviado. */
public record PagamentoEvento(String id, Long assinaturaId, boolean aprovado) {
}
