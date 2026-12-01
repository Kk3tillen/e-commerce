package com.br.ecommerce.demo.controller.dto;

import java.math.BigDecimal;
import java.util.List;

import com.br.ecommerce.demo.service.Venda;

public record VendaResponse(BigDecimal total, List<ItemVendaResponse> itens) {

	public static VendaResponse de(Venda venda) {
		return new VendaResponse(venda.total(), venda.itens().stream().map(ItemVendaResponse::de).toList());
	}

}
