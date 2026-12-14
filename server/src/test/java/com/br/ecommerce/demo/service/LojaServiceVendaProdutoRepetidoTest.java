package com.br.ecommerce.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.br.ecommerce.demo.entity.Produto;
import com.br.ecommerce.demo.exception.EstoqueInsuficienteException;
import com.br.ecommerce.demo.repository.ProdutoRepository;

class LojaServiceVendaProdutoRepetidoTest {

	private ProdutoRepository repository;
	private LojaService service;
	private Produto produto;

	@BeforeEach
	void setUp() {
		repository = mock(ProdutoRepository.class);
		service = new LojaService(repository);
		produto = new Produto(123, new BigDecimal("10.00"));
		produto.adicionarEstoque(8);
		when(repository.findById(123)).thenReturn(Optional.of(produto));
	}

	@Test
	void produtoRepetidoSomaAsQuantidadesERecusaVendaAcimaDoEstoque() {
		List<ItemVenda> itens = List.of(new ItemVenda(123, 5), new ItemVenda(123, 5));

		assertThrows(EstoqueInsuficienteException.class, () -> service.realizarVenda(itens));

		assertEquals(8, produto.getEstoque());
		verify(repository, never()).saveAll(any());
	}

	@Test
	void produtoRepetidoDentroDoEstoqueBaixaATotalidade() {
		List<ItemVenda> itens = List.of(new ItemVenda(123, 3), new ItemVenda(123, 4));

		service.realizarVenda(itens);

		assertEquals(1, produto.getEstoque());
	}
}
