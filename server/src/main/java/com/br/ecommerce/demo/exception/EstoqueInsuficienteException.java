package com.br.ecommerce.demo.exception;

public class EstoqueInsuficienteException extends NegocioException {

	public EstoqueInsuficienteException(Integer codigo, int disponivel, long pedido) {
		super("Estoque insuficiente para o produto " + codigo + ": disponível " + disponivel + ", pedido " + pedido);
	}

}
