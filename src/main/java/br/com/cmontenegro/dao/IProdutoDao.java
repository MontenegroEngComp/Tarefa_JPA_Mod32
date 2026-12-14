package br.com.cmontenegro.dao;

import br.com.cmontenegro.domain.Produto;
import java.util.List;

public interface IProdutoDao {

    Produto cadastrar(Produto produto);

    Produto buscarPorId(Long id);

    Produto alterar(Produto produto);

    void excluir(Produto produto);

    List<Produto> buscarTodos();
}
