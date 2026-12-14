package com.br.ecommerce.demo.controller.dto;

import java.math.BigDecimal;

import com.br.ecommerce.demo.entity.Produto;
import com.br.ecommerce.demo.entity.TipoProduto;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ProdutoResponse(Integer codigo, BigDecimal preco, int estoque, TipoProduto tipo, Integer pontuacao) {

	public static ProdutoResponse de(Produto produto) {
		return new ProdutoResponse(produto.getCodigo(), produto.getPreco(), produto.getEstoque(),
				produto.getTipo(), produto.getPontuacao());
	}

}
