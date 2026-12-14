package com.br.ecommerce.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.br.ecommerce.demo.entity.Produto;
import com.br.ecommerce.demo.exception.DadoInvalidoException;
import com.br.ecommerce.demo.exception.EstoqueInsuficienteException;
import com.br.ecommerce.demo.exception.ProdutoNaoEncontradoException;
import com.br.ecommerce.demo.repository.ProdutoRepository;

class LojaServiceSaidaTest {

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
		when(repository.save(produto)).thenReturn(produto);
	}

	@Test
	void saidaSubtraiQuantidadeDoEstoque() {
		Produto atualizado = service.saidaEstoque(123, 10);
		assertEquals(5, atualizado.getEstoque());
		verify(repository).save(atualizado);
	}

	@Test
	void saidaIgualAoEstoqueZeraEstoque() {
		Produto atualizado = service.saidaEstoque(123, 15);
		assertEquals(0, atualizado.getEstoque());
	}

	@Test
	void saidaMaiorQueEstoqueLancaErroSemAlterarEstoque() {
		EstoqueInsuficienteException e = assertThrows(EstoqueInsuficienteException.class,
				() -> service.saidaEstoque(123, 16));
		assertEquals("Estoque insuficiente para o produto 123", e.getMessage());
		assertEquals(15, produto.getEstoque());
		verify(repository, never()).save(any());
	}

	@Test
	void saidaRejeitaQuantidadeInvalidaOuProdutoInexistente() {
		assertThrows(DadoInvalidoException.class, () -> service.saidaEstoque(123, null));
		assertThrows(DadoInvalidoException.class, () -> service.saidaEstoque(123, 0));
		assertThrows(DadoInvalidoException.class, () -> service.saidaEstoque(123, -1));
		assertEquals(15, produto.getEstoque());
		verify(repository, never()).save(any());
		assertThrows(ProdutoNaoEncontradoException.class, () -> service.saidaEstoque(999, 1));
	}
}
