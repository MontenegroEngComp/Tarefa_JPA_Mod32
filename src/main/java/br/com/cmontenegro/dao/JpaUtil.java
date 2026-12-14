package br.com.cmontenegro.dao;

import java.util.HashMap;
import java.util.Map;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

// Guarda a única EntityManagerFactory do programa, porque criá-la é demorado:
// o Hibernate lê o mapeamento e confere as tabelas do banco.
class JpaUtil {

    private static EntityManagerFactory fabrica;

    private JpaUtil() {
    }

    static synchronized EntityManager criarEntityManager() {
        if (fabrica == null) {
            fabrica = Persistence.createEntityManagerFactory("ExemploJPA", lerConfiguracao());
        }
        return fabrica.createEntityManager();
    }

    // As variáveis de ambiente, quando existem, valem no lugar do persistence.xml.
    private static Map<String, String> lerConfiguracao() {
        Map<String, String> configuracao = new HashMap<>();
        adicionar(configuracao, "javax.persistence.jdbc.url", "BANCO_URL");
        adicionar(configuracao, "javax.persistence.jdbc.user", "BANCO_USUARIO");
        adicionar(configuracao, "javax.persistence.jdbc.password", "BANCO_SENHA");
        return configuracao;
    }

    private static void adicionar(Map<String, String> configuracao, String propriedade, String variavel) {
        String valor = System.getenv(variavel);
        if (valor != null) {
            configuracao.put(propriedade, valor);
        }
    }
}
