package com.br.ecommerce.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.br.ecommerce.demo.entity.Produto;
import com.br.ecommerce.demo.exception.DadoInvalidoException;
import com.br.ecommerce.demo.exception.EstoqueInsuficienteException;
import com.br.ecommerce.demo.exception.ProdutoNaoEncontradoException;
import com.br.ecommerce.demo.repository.ProdutoRepository;

class LojaServiceVendaTest {

	private ProdutoRepository repository;
	private LojaService service;
	private Produto caneta;
	private Produto caderno;

	@BeforeEach
	void setUp() {
		repository = mock(ProdutoRepository.class);
		service = new LojaService(repository);
		caneta = produto(1, "2.50", 10);
		caderno = produto(2, "15.00", 3);
		when(repository.findById(anyInt())).thenReturn(Optional.empty());
		when(repository.findById(1)).thenReturn(Optional.of(caneta));
		when(repository.findById(2)).thenReturn(Optional.of(caderno));
	}

	@Test
	void vendaCalculaSubtotaisTotalEDaBaixaNoEstoque() {
		Venda venda = service.realizarVenda(List.of(new ItemVenda(1, 4), new ItemVenda(2, 2)));

		assertEquals(new BigDecimal("40.00"), venda.total());
		assertEquals(List.of(
				new ItemVendido(1, 4, new BigDecimal("10.00"), 6),
				new ItemVendido(2, 2, new BigDecimal("30.00"), 1)), venda.itens());
		assertEquals(6, caneta.getEstoque());
		assertEquals(1, caderno.getEstoque());
	}

	@Test
	void listaAusenteOuVaziaLancaErro() {
		assertThrows(DadoInvalidoException.class, () -> service.realizarVenda(null));
		assertThrows(DadoInvalidoException.class, () -> service.realizarVenda(List.of()));
	}

	@Test
	void campoInvalidoLancaErroSemAlterarEstoque() {
		List<ItemVenda> itemNulo = new ArrayList<>();
		itemNulo.add(new ItemVenda(1, 1));
		itemNulo.add(null);

		assertThrows(DadoInvalidoException.class, () -> service.realizarVenda(itemNulo));
		assertThrows(DadoInvalidoException.class,
				() -> service.realizarVenda(List.of(new ItemVenda(1, 1), new ItemVenda(null, 1))));
		assertThrows(DadoInvalidoException.class,
				() -> service.realizarVenda(List.of(new ItemVenda(1, 1), new ItemVenda(2, null))));
		assertThrows(DadoInvalidoException.class,
				() -> service.realizarVenda(List.of(new ItemVenda(1, 1), new ItemVenda(2, 0))));
		assertThrows(DadoInvalidoException.class,
				() -> service.realizarVenda(List.of(new ItemVenda(1, 1), new ItemVenda(2, -1))));
		assertEstoqueIntacto();
	}

	@Test
	void produtoInexistenteLancaErroSemAlterarEstoque() {
		assertThrows(ProdutoNaoEncontradoException.class,
				() -> service.realizarVenda(List.of(new ItemVenda(1, 1), new ItemVenda(99, 1))));
		assertEstoqueIntacto();
	}

	@Test
	void estoqueInsuficienteLancaErroSemAlterarEstoque() {
		EstoqueInsuficienteException e = assertThrows(EstoqueInsuficienteException.class,
				() -> service.realizarVenda(List.of(new ItemVenda(1, 1), new ItemVenda(2, 4))));
		assertEquals("Estoque insuficiente para o produto 2", e.getMessage());
		assertEstoqueIntacto();
	}

	@Test
	void mesmoProdutoEmVariosItensSomaAsQuantidadesNaValidacao() {
		assertThrows(EstoqueInsuficienteException.class,
				() -> service.realizarVenda(List.of(new ItemVenda(2, 2), new ItemVenda(2, 2))));
		assertEstoqueIntacto();
	}

	private void assertEstoqueIntacto() {
		assertEquals(10, caneta.getEstoque());
		assertEquals(3, caderno.getEstoque());
		verify(repository, never()).saveAll(any());
	}

	private static Produto produto(int codigo, String preco, int estoque) {
		Produto p = new Produto(codigo, new BigDecimal(preco));
		p.adicionarEstoque(estoque);
		return p;
	}

}
