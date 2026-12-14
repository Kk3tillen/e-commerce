package com.br.ecommerce.demo.controller.dto;

import com.br.ecommerce.demo.entity.Produto;

public record EstoqueResponse(Integer codigo, int estoque) {

	public static EstoqueResponse de(Produto produto) {
		return new EstoqueResponse(produto.getCodigo(), produto.getEstoque());
	}
}
