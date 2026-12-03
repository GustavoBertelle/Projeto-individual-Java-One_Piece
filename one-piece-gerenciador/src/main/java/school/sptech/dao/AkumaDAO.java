package school.sptech.dao;

import school.sptech.exceptions.BancoDadosException;
import school.sptech.modelo.AkumaNoMi;
import school.sptech.modelo.TipoAkuma;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class AkumaDAO {

    public AkumaNoMi inserir(AkumaNoMi akuma) {
        String sql = "INSERT INTO akuma_no_mi (nome, tipo, descricao, bonus_poder) VALUES (?, ?, ?, ?)";
        try (Connection c = ConexaoBanco.abrir();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, akuma.getNome());
            ps.setString(2, akuma.getTipo().name());
            ps.setString(3, akuma.getDescricao());
            ps.setInt(4, akuma.getBonusPoder());
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    akuma.setId(chaves.getInt(1));
                }
            }
            return akuma;
        } catch (SQLException e) {
            throw new BancoDadosException("Erro ao salvar a Akuma no Mi: " + e.getMessage(), e);
        }
    }

    public List<AkumaNoMi> listarTodos() {
        return consultar("SELECT * FROM akuma_no_mi ORDER BY nome");
    }

    /** Frutas que ainda não têm dono. */
    public List<AkumaNoMi> listarLivres() {
        return consultar("SELECT * FROM akuma_no_mi WHERE id NOT IN "
                + "(SELECT akuma_id FROM pirata WHERE akuma_id IS NOT NULL) ORDER BY nome");
    }

    public AkumaNoMi buscarPorNome(String nome) {
        for (AkumaNoMi akuma : listarTodos()) {
            if (akuma.getNome().equalsIgnoreCase(nome.trim())) {
                return akuma;
            }
        }
        return null;
    }

    public boolean existePorNome(String nome) {
        return buscarPorNome(nome) != null;
    }

    public int contar() {
        try (Connection c = ConexaoBanco.abrir();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM akuma_no_mi")) {
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            throw new BancoDadosException("Erro ao contar Akumas no Mi: " + e.getMessage(), e);
        }
    }

    /** True se algum pirata (exceto ignorarPirataId) já usa a fruta. */
    public boolean estaEmUso(int akumaId, Integer ignorarPirataId) {
        String sql = "SELECT COUNT(*) FROM pirata WHERE akuma_id = ? AND id <> ?";
        try (Connection c = ConexaoBanco.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, akumaId);
            ps.setInt(2, ignorarPirataId == null ? -1 : ignorarPirataId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new BancoDadosException("Erro ao verificar uso da Akuma no Mi: " + e.getMessage(), e);
        }
    }

    private List<AkumaNoMi> consultar(String sql) {
        List<AkumaNoMi> lista = new ArrayList<>();
        try (Connection c = ConexaoBanco.abrir();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                AkumaNoMi akuma = new AkumaNoMi(rs.getString("nome"),
                        TipoAkuma.valueOf(rs.getString("tipo")),
                        rs.getString("descricao"), rs.getInt("bonus_poder"));
                akuma.setId(rs.getInt("id"));
                lista.add(akuma);
            }
            return lista;
        } catch (SQLException e) {
            throw new BancoDadosException("Erro ao listar Akumas no Mi: " + e.getMessage(), e);
        }
    }
}
