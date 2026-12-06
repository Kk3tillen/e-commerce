package com.br.ecommerce.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.br.ecommerce.demo.entity.Produto;
import com.br.ecommerce.demo.exception.ProdutoJaExisteException;
import com.br.ecommerce.demo.repository.ProdutoRepository;

class LojaServiceTest {

	private ProdutoRepository repository;
	private LojaService service;

	@BeforeEach
	void setUp() {
		repository = mock(ProdutoRepository.class);
		service = new LojaService(repository);
		when(repository.save(any(Produto.class))).thenAnswer(invocation -> invocation.getArgument(0));
	}

	@Test
	void cadastrarProdutoComCodigoPrecoEEstoqueZero() {
		Produto produto = service.cadastrarProduto(1, new BigDecimal("10.50"));

		assertEquals(1, produto.getCodigo());
		assertEquals(new BigDecimal("10.50"), produto.getPreco());
		assertEquals(0, produto.getEstoque());
	}

	@Test
	void cadastrarProdutoComCodigoJaCadastradoLancaErro() {
		when(repository.existsById(1)).thenReturn(true);

		assertThrows(ProdutoJaExisteException.class,
				() -> service.cadastrarProduto(1, new BigDecimal("10.50")));
		verify(repository, never()).save(any());
	}

}
