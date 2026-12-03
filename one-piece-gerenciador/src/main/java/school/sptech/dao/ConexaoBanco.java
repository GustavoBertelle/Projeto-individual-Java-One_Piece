package school.sptech.dao;

import school.sptech.exceptions.BancoDadosException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Abre conexões JDBC. Lê o db.properties da pasta onde o programa roda
 * (se existir) ou o que vem dentro do projeto.
 */
public final class ConexaoBanco {
    private static Properties config;

    private ConexaoBanco() { }

    public static Connection abrir() {
        Properties p = carregarConfig();
        String tipo = p.getProperty("db.tipo", "h2").trim().toLowerCase();
        try {
            return DriverManager.getConnection(
                    p.getProperty(tipo + ".url"),
                    p.getProperty(tipo + ".usuario", ""),
                    p.getProperty(tipo + ".senha", ""));
        } catch (SQLException e) {
            throw new BancoDadosException("Não foi possível conectar ao banco (" + tipo + "): "
                    + e.getMessage(), e);
        }
    }

    /** Cria as tabelas caso ainda não existam. */
    public static void inicializar() {
        try (Connection conexao = abrir(); Statement st = conexao.createStatement()) {
            for (String comando : lerComandosDoEsquema()) {
                st.execute(comando);
            }
        } catch (SQLException e) {
            throw new BancoDadosException("Erro ao criar as tabelas: " + e.getMessage(), e);
        }
    }

    private static synchronized Properties carregarConfig() {
        if (config != null) {
            return config;
        }
        Properties p = new Properties();
        try {
            Path externo = Path.of("db.properties");
            if (Files.exists(externo)) {
                try (InputStream in = Files.newInputStream(externo)) {
                    p.load(in);
                }
            } else {
                try (InputStream in = ConexaoBanco.class.getResourceAsStream("/db.properties")) {
                    if (in == null) {
                        throw new BancoDadosException("Arquivo db.properties não encontrado.", null);
                    }
                    p.load(in);
                }
            }
        } catch (IOException e) {
            throw new BancoDadosException("Erro ao ler db.properties: " + e.getMessage(), e);
        }
        config = p;
        return config;
    }

    private static String[] lerComandosDoEsquema() {
        try (InputStream in = ConexaoBanco.class.getResourceAsStream("/schema.sql")) {
            if (in == null) {
                throw new BancoDadosException("Arquivo schema.sql não encontrado.", null);
            }
            StringBuilder sql = new StringBuilder();
            try (BufferedReader leitor = new BufferedReader(
                    new InputStreamReader(in, StandardCharsets.UTF_8))) {
                String linha;
                while ((linha = leitor.readLine()) != null) {
                    int comentario = linha.indexOf("--");
                    if (comentario >= 0) {
                        linha = linha.substring(0, comentario);
                    }
                    sql.append(linha).append('\n');
                }
            }
            return java.util.Arrays.stream(sql.toString().split(";"))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .toArray(String[]::new);
        } catch (IOException e) {
            throw new BancoDadosException("Erro ao ler schema.sql: " + e.getMessage(), e);
        }
    }
}
