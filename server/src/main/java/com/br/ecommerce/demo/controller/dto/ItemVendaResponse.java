package com.br.ecommerce.demo.controller.dto;

import java.math.BigDecimal;

import com.br.ecommerce.demo.service.ItemVendido;

public record ItemVendaResponse(int codigo, int quantidade, BigDecimal subtotal, int estoque) {

	public static ItemVendaResponse de(ItemVendido item) {
		return new ItemVendaResponse(item.codigo(), item.quantidade(), item.subtotal(), item.estoque());
	}

}
