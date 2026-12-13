package com.br.ecommerce.demo.exception;

public class EstoqueInsuficienteException extends NegocioException {

	public EstoqueInsuficienteException(Integer codigo) {
		super("Estoque insuficiente para o produto " + codigo);
	}

}
