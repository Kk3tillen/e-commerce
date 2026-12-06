package com.br.ecommerce.demo.controller.dto;

import java.util.List;

public record VendaRequest(List<ItemVendaRequest> itens) {
}
