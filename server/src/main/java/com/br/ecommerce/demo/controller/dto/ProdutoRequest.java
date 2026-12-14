package com.br.ecommerce.demo.controller.dto;

import java.math.BigDecimal;

import com.br.ecommerce.demo.entity.TipoProduto;

public record ProdutoRequest(Integer codigo, BigDecimal preco, TipoProduto tipo, Integer estoque) {
}
