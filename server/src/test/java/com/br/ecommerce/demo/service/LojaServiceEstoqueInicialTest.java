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
import com.br.ecommerce.demo.entity.TipoProduto;
import com.br.ecommerce.demo.exception.DadoInvalidoException;
import com.br.ecommerce.demo.repository.ProdutoRepository;

class LojaServiceEstoqueInicialTest {

	private ProdutoRepository repository;
	private LojaService service;

	@BeforeEach
	void setUp() {
		repository = mock(ProdutoRepository.class);
		service = new LojaService(repository);
		when(repository.save(any(Produto.class))).thenAnswer(i -> i.getArgument(0));
	}

	@Test
	void cadastroComEstoqueInicialGuardaAQuantidade() {
		Produto p = service.cadastrarProduto(1, new BigDecimal("59.90"), TipoProduto.NORMAL, 20);
		assertEquals(20, p.getEstoque());
	}

	@Test
	void cadastroSemEstoqueComecaEmZero() {
		Produto p = service.cadastrarProduto(2, new BigDecimal("59.90"), TipoProduto.NORMAL, null);
		assertEquals(0, p.getEstoque());
	}

	@Test
	void cadastroComEstoqueNegativoERecusadoSemSalvar() {
		assertThrows(DadoInvalidoException.class,
				() -> service.cadastrarProduto(3, new BigDecimal("59.90"), TipoProduto.NORMAL, -1));
		verify(repository, never()).save(any(Produto.class));
	}

}
