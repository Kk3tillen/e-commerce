package com.br.ecommerce.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.br.ecommerce.demo.entity.Produto;
import com.br.ecommerce.demo.exception.DadoInvalidoException;
import com.br.ecommerce.demo.exception.ProdutoNaoEncontradoException;
import com.br.ecommerce.demo.repository.ProdutoRepository;

class LojaServiceEstoqueTest {

	private ProdutoRepository repository;
	private LojaService service;
	private Produto produto;

	@BeforeEach
	void setUp() {
		repository = mock(ProdutoRepository.class);
		service = new LojaService(repository);
		produto = new Produto(123, new BigDecimal("59.90"));
		produto.adicionarEstoque(15);
		when(repository.findById(123)).thenReturn(Optional.of(produto));
	}

	@Test
	void consultarEstoqueRetornaQuantidadeAtual() {
		Produto encontrado = service.consultarEstoque(123);
		assertEquals(123, encontrado.getCodigo());
		assertEquals(15, encontrado.getEstoque());
	}

	@Test
	void consultarEstoqueRejeitaCodigoAusenteOuInexistente() {
		assertThrows(DadoInvalidoException.class, () -> service.consultarEstoque(null));
		assertThrows(ProdutoNaoEncontradoException.class, () -> service.consultarEstoque(999));
	}
}
