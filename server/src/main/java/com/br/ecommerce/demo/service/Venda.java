package com.br.ecommerce.demo.service;

import java.math.BigDecimal;
import java.util.List;

/** Resultado de uma venda concluída. */
public record Venda(BigDecimal total, List<ItemVendido> itens) {
}
