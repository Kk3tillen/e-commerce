package com.br.ecommerce.demo.service;

import java.math.BigDecimal;

/** Resultado de um item da venda, com o subtotal e o estoque que restou. */
public record ItemVendido(int codigo, int quantidade, BigDecimal subtotal, int estoque) {
}
