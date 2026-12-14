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
import com.br.ecommerce.demo.exception.ProdutoNaoEncontradoException;
import com.br.ecommerce.demo.repository.ProdutoRepository;

class LojaServiceEntradaTest {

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
	void entradaAcrescentaQuantidadeAoEstoque() {
		Produto atualizado = service.entradaEstoque(123, 10);
		assertEquals(25, atualizado.getEstoque());
		verify(repository).save(atualizado);
	}

	@Test
	void entradaRejeitaQuantidadeAusenteOuNaoPositiva() {
		assertThrows(DadoInvalidoException.class, () -> service.entradaEstoque(123, null));
		assertThrows(DadoInvalidoException.class, () -> service.entradaEstoque(123, 0));
		assertThrows(DadoInvalidoException.class, () -> service.entradaEstoque(123, -1));
		assertEquals(15, produto.getEstoque());
		verify(repository, never()).save(any());
	}

	@Test
	void entradaRejeitaProdutoInexistente() {
		assertThrows(ProdutoNaoEncontradoException.class, () -> service.entradaEstoque(999, 10));
	}
}
