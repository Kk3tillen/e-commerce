package com.br.ecommerce.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;

import com.br.ecommerce.demo.entity.Produto;
import com.br.ecommerce.demo.entity.TipoProduto;
import com.br.ecommerce.demo.exception.DadoInvalidoException;
import com.br.ecommerce.demo.repository.ProdutoRepository;

class LojaServiceReajusteTest {

	private ProdutoRepository repository;
	private LojaService service;
	private Produto normal;
	private Produto destaque;
	private Produto importado;

	@BeforeEach
	void setUp() {
		repository = mock(ProdutoRepository.class);
		service = new LojaService(repository);
		normal = new Produto(1, new BigDecimal("200.00"), TipoProduto.NORMAL);
		destaque = new Produto(2, new BigDecimal("200.00"), TipoProduto.DESTAQUE);
		importado = new Produto(3, new BigDecimal("200.00"), TipoProduto.IMPORTADO);
		when(repository.findAll(any(Sort.class))).thenReturn(List.of(normal, destaque, importado));
	}

	@Test
	void reajusteAplicaATaxaSoAosImportados() {
		List<Produto> reajustados = service.reajustarImportados(new BigDecimal("10.5"));

		assertEquals(new BigDecimal("221.00"), importado.getPreco());
		assertEquals(new BigDecimal("200.00"), normal.getPreco());
		assertEquals(new BigDecimal("200.00"), destaque.getPreco());
		assertEquals(List.of(importado), reajustados);
	}

	@Test
	void reajusteArredondaParaDuasCasas() {
		Produto outro = new Produto(4, new BigDecimal("10.00"), TipoProduto.IMPORTADO);
		when(repository.findAll(any(Sort.class))).thenReturn(List.of(outro));

		service.reajustarImportados(new BigDecimal("3.33"));

		assertEquals(new BigDecimal("10.33"), outro.getPreco());
	}

	@Test
	void taxaNegativaAplicaDesconto() {
		service.reajustarImportados(new BigDecimal("-10"));

		assertEquals(new BigDecimal("180.00"), importado.getPreco());
	}

	@Test
	void semImportadosDevolveListaVaziaESemAlterarNada() {
		when(repository.findAll(any(Sort.class))).thenReturn(List.of(normal, destaque));

		assertTrue(service.reajustarImportados(new BigDecimal("10")).isEmpty());
		assertEquals(new BigDecimal("200.00"), normal.getPreco());
	}

	@Test
	void taxaInvalidaLancaErroSemAlterarPrecos() {
		assertThrows(DadoInvalidoException.class, () -> service.reajustarImportados(null));
		assertThrows(DadoInvalidoException.class, () -> service.reajustarImportados(new BigDecimal("-100")));

		assertEquals(new BigDecimal("200.00"), importado.getPreco());
		verify(repository, never()).saveAll(any());
	}
}
