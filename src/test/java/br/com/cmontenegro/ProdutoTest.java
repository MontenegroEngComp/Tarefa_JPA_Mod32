package br.com.cmontenegro;

import static org.junit.Assert.assertNotNull;

import br.com.cmontenegro.dao.IProdutoDao;
import br.com.cmontenegro.dao.ProdutoDao;
import br.com.cmontenegro.domain.Produto;
import java.math.BigDecimal;
import org.junit.Test;

public class ProdutoTest {

    private final IProdutoDao produtoDao = new ProdutoDao();

    @Test
    public void cadastrar() {
        Produto produto = new Produto();
        produto.setCodigo("A1");
        produto.setNome("Teclado");
        produto.setValor(new BigDecimal("120.00"));

        produto = produtoDao.cadastrar(produto);

        assertNotNull(produto);
        assertNotNull(produto.getId());
    }
}
