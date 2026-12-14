package br.com.cmontenegro;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;

import br.com.cmontenegro.dao.IProdutoDao;
import br.com.cmontenegro.dao.ProdutoDao;
import br.com.cmontenegro.domain.Produto;
import java.math.BigDecimal;
import java.util.List;
import javax.persistence.PersistenceException;
import org.junit.After;
import org.junit.Test;

public class ProdutoTest {

    private final IProdutoDao produtoDao = new ProdutoDao();

    // Apaga todos os produtos, para cada teste deixar a tabela vazia.
    // Só pode ser usado em um banco de testes.
    @After
    public void limparTabela() {
        for (Produto produto : produtoDao.buscarTodos()) {
            produtoDao.excluir(produto);
        }
    }

    @Test
    public void cadastrar() {
        Produto produto = criarProduto("A1", "Teclado", "120.00");

        assertNotNull(produto);
        assertNotNull(produto.getId());
    }

    @Test
    public void buscarPorId() {
        Produto produto = criarProduto("A1", "Teclado", "120.00");

        Produto produtoBD = produtoDao.buscarPorId(produto.getId());
        assertNotNull(produtoBD);
        assertEquals("A1", produtoBD.getCodigo());
        assertEquals("Teclado", produtoBD.getNome());
        assertEquals(new BigDecimal("120.00"), produtoBD.getValor());
    }

    @Test
    public void alterar() {
        Produto produto = criarProduto("A1", "Teclado", "120.00");
        Produto outro = criarProduto("A2", "Mouse", "59.90");
        produto.setCodigo("A3");
        produto.setNome("Teclado sem fio");
        produto.setValor(new BigDecimal("150.00"));
        produtoDao.alterar(produto);

        Produto produtoBD = produtoDao.buscarPorId(produto.getId());
        assertEquals("A3", produtoBD.getCodigo());
        assertEquals("Teclado sem fio", produtoBD.getNome());
        assertEquals(new BigDecimal("150.00"), produtoBD.getValor());
        assertEquals("Mouse", produtoDao.buscarPorId(outro.getId()).getNome());
    }

    @Test
    public void excluir() {
        Produto produto = criarProduto("A1", "Teclado", "120.00");
        Produto outro = criarProduto("A2", "Mouse", "59.90");
        produtoDao.excluir(produto);

        assertNull(produtoDao.buscarPorId(produto.getId()));
        assertNotNull(produtoDao.buscarPorId(outro.getId()));
    }

    @Test
    public void buscarTodos() {
        criarProduto("A1", "Teclado", "120.00");
        criarProduto("A2", "Mouse", "59.90");

        List<Produto> lista = produtoDao.buscarTodos();
        assertEquals(2, lista.size());
        assertEquals("A1", lista.get(0).getCodigo());
        assertEquals("A2", lista.get(1).getCodigo());
    }

    @Test
    public void alterarInexistente() {
        Produto produto = criarProduto("A1", "Teclado", "120.00");
        produtoDao.excluir(produto);

        assertThrows(IllegalArgumentException.class, () -> produtoDao.alterar(produto));
        assertEquals(0, produtoDao.buscarTodos().size());
    }

    @Test
    public void alterarSemId() {
        Produto produto = novoProduto("A1", "Teclado", "120.00");

        assertThrows(IllegalArgumentException.class, () -> produtoDao.alterar(produto));
        assertEquals(0, produtoDao.buscarTodos().size());
    }

    @Test
    public void codigoRepetidoNaoAtrapalhaOProximoCadastro() {
        criarProduto("A1", "Teclado", "120.00");

        assertThrows(PersistenceException.class, () -> criarProduto("A1", "Mouse", "59.90"));

        criarProduto("A2", "Mouse", "59.90");
        assertEquals(2, produtoDao.buscarTodos().size());
    }

    @Test
    public void excluirDuasVezes() {
        Produto produto = criarProduto("A1", "Teclado", "120.00");
        criarProduto("A2", "Mouse", "59.90");

        produtoDao.excluir(produto);
        produtoDao.excluir(produto);

        assertEquals(1, produtoDao.buscarTodos().size());
    }

    private Produto criarProduto(String codigo, String nome, String valor) {
        return produtoDao.cadastrar(novoProduto(codigo, nome, valor));
    }

    private Produto novoProduto(String codigo, String nome, String valor) {
        Produto produto = new Produto();
        produto.setCodigo(codigo);
        produto.setNome(nome);
        produto.setValor(new BigDecimal(valor));
        return produto;
    }
}
