package com.br.ecommerce.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.br.ecommerce.demo.entity.Produto;
import com.br.ecommerce.demo.entity.TipoProduto;
import com.br.ecommerce.demo.exception.EstoqueInsuficienteException;
import com.br.ecommerce.demo.repository.ProdutoRepository;

class LojaServiceTipoProdutoTest {

	private ProdutoRepository repository;
	private LojaService service;

	@BeforeEach
	void setUp() {
		repository = mock(ProdutoRepository.class);
		service = new LojaService(repository);
		when(repository.save(any(Produto.class))).thenAnswer(i -> i.getArgument(0));
	}

	@Test
	void cadastroSemTipoViraNormalSemPontuacao() {
		Produto p = service.cadastrarProduto(1, new BigDecimal("10.00"), null);
		assertEquals(TipoProduto.NORMAL, p.getTipo());
		assertNull(p.getPontuacao());
		assertEquals(0, p.getEstoque());
	}

	@Test
	void cadastroDeDestaqueComecaCom10Pontos() {
		Produto p = service.cadastrarProduto(2, new BigDecimal("10.00"), TipoProduto.DESTAQUE);
		assertEquals(TipoProduto.DESTAQUE, p.getTipo());
		assertEquals(10, p.getPontuacao());
		assertEquals(0, p.getEstoque());
	}

	@Test
	void cadastroDeImportadoGuardaOTipo() {
		Produto p = service.cadastrarProduto(3, new BigDecimal("10.00"), TipoProduto.IMPORTADO);
		assertEquals(TipoProduto.IMPORTADO, p.getTipo());
		assertNull(p.getPontuacao());
	}

	@Test
	void venda54UnidadesDeDestaqueGanha5Pontos() {
		Produto destaque = produto(1, TipoProduto.DESTAQUE, 100);
		when(repository.findById(1)).thenReturn(Optional.of(destaque));

		service.realizarVenda(List.of(new ItemVenda(1, 54)));

		assertEquals(15, destaque.getPontuacao());
		assertEquals(46, destaque.getEstoque());
	}

	@Test
	void vendaDeMenosDe10UnidadesNaoGanhaPonto() {
		Produto destaque = produto(1, TipoProduto.DESTAQUE, 100);
		when(repository.findById(1)).thenReturn(Optional.of(destaque));

		service.realizarVenda(List.of(new ItemVenda(1, 9)));

		assertEquals(10, destaque.getPontuacao());
	}

	@Test
	void vendaDeProdutoNormalNaoTemPontuacao() {
		Produto normal = produto(1, TipoProduto.NORMAL, 100);
		when(repository.findById(1)).thenReturn(Optional.of(normal));

		service.realizarVenda(List.of(new ItemVenda(1, 54)));

		assertNull(normal.getPontuacao());
	}

	@Test
	void vendaRecusadaNaoAlteraPontuacao() {
		Produto destaque = produto(1, TipoProduto.DESTAQUE, 5);
		when(repository.findById(1)).thenReturn(Optional.of(destaque));

		assertThrows(EstoqueInsuficienteException.class,
				() -> service.realizarVenda(List.of(new ItemVenda(1, 50))));

		assertEquals(10, destaque.getPontuacao());
		assertEquals(5, destaque.getEstoque());
	}

	private static Produto produto(int codigo, TipoProduto tipo, int estoque) {
		Produto p = new Produto(codigo, new BigDecimal("10.00"), tipo);
		p.adicionarEstoque(estoque);
		return p;
	}
}
