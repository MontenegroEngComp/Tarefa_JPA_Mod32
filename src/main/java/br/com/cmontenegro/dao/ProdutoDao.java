package br.com.cmontenegro.dao;

import br.com.cmontenegro.domain.Produto;
import java.util.List;
import java.util.function.Function;
import javax.persistence.EntityManager;

public class ProdutoDao implements IProdutoDao {

    @Override
    public Produto cadastrar(Produto produto) {
        return executar(entityManager -> {
            entityManager.persist(produto);
            return produto;
        });
    }

    @Override
    public Produto buscarPorId(Long id) {
        return executar(entityManager -> entityManager.find(Produto.class, id));
    }

    @Override
    public Produto alterar(Produto produto) {
        return executar(entityManager -> {
            // Sem esta conferência, o merge cadastraria um produto novo.
            if (produto.getId() == null || entityManager.find(Produto.class, produto.getId()) == null) {
                throw new IllegalArgumentException("Para alterar, use um produto que está no banco");
            }
            return entityManager.merge(produto);
        });
    }

    @Override
    public void excluir(Produto produto) {
        executar(entityManager -> {
            Produto produtoBD = entityManager.find(Produto.class, produto.getId());
            if (produtoBD != null) {
                entityManager.remove(produtoBD);
            }
            return null;
        });
    }

    @Override
    public List<Produto> buscarTodos() {
        return executar(entityManager -> entityManager
                .createQuery("SELECT p FROM Produto p ORDER BY p.id", Produto.class)
                .getResultList());
    }

    // Faz a operação dentro de uma transação. Se algo falhar, desfaz tudo.
    // O EntityManager é fechado nos dois casos.
    private <T> T executar(Function<EntityManager, T> operacao) {
        EntityManager entityManager = JpaUtil.criarEntityManager();
        try {
            entityManager.getTransaction().begin();
            T resultado = operacao.apply(entityManager);
            entityManager.getTransaction().commit();
            return resultado;
        } catch (RuntimeException e) {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            throw e;
        } finally {
            entityManager.close();
        }
    }
}
