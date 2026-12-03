package school.sptech.dao;

import school.sptech.exceptions.BancoDadosException;
import school.sptech.modelo.AkumaNoMi;
import school.sptech.modelo.Ataque;
import school.sptech.modelo.Funcao;
import school.sptech.modelo.TipoAtaque;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AtaqueDAO {
    private final AkumaDAO akumaDAO = new AkumaDAO();

    public Ataque inserir(Ataque ataque) {
        String sql = "INSERT INTO ataque (nome, tipo, poder_base, precisao, funcao, akuma_id, descricao) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = ConexaoBanco.abrir();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, ataque.getNome());
            ps.setString(2, ataque.getTipo().name());
            ps.setInt(3, ataque.getPoderBase());
            ps.setInt(4, ataque.getPrecisao());
            ps.setString(5, ataque.getFuncao() == null ? null : ataque.getFuncao().name());
            if (ataque.getAkuma() == null) {
                ps.setNull(6, java.sql.Types.INTEGER);
            } else {
                ps.setInt(6, ataque.getAkuma().getId());
            }
            ps.setString(7, ataque.getDescricao());
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    ataque.setId(chaves.getInt(1));
                }
            }
            return ataque;
        } catch (SQLException e) {
            throw new BancoDadosException("Erro ao salvar o ataque: " + e.getMessage(), e);
        }
    }

    public List<Ataque> listarTodos() {
        Map<Integer, AkumaNoMi> akumas = mapaDeAkumas();
        List<Ataque> lista = new ArrayList<>();
        try (Connection c = ConexaoBanco.abrir();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM ataque ORDER BY id")) {
            while (rs.next()) {
                lista.add(mapear(rs, akumas));
            }
            return lista;
        } catch (SQLException e) {
            throw new BancoDadosException("Erro ao listar ataques: " + e.getMessage(), e);
        }
    }

    /** Golpes que um pirata dessa função e com essa fruta (ou sem fruta) pode aprender. */
    public List<Ataque> listarDisponiveis(Funcao funcao, AkumaNoMi akuma) {
        List<Ataque> resultado = new ArrayList<>();
        for (Ataque ataque : listarTodos()) {
            boolean exclusivoDeFruta = ataque.getAkuma() != null;
            boolean liberado = exclusivoDeFruta
                    ? akuma != null && akuma.getId() != null && akuma.getId().equals(ataque.getAkuma().getId())
                    : ataque.getFuncao() == null || ataque.getFuncao() == funcao;
            if (liberado) {
                resultado.add(ataque);
            }
        }
        return resultado;
    }

    public Ataque buscarPorNome(String nome) {
        for (Ataque ataque : listarTodos()) {
            if (ataque.getNome().equalsIgnoreCase(nome.trim())) {
                return ataque;
            }
        }
        return null;
    }

    public int contar() {
        try (Connection c = ConexaoBanco.abrir();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM ataque")) {
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            throw new BancoDadosException("Erro ao contar ataques: " + e.getMessage(), e);
        }
    }

    Map<Integer, AkumaNoMi> mapaDeAkumas() {
        Map<Integer, AkumaNoMi> mapa = new HashMap<>();
        for (AkumaNoMi akuma : akumaDAO.listarTodos()) {
            mapa.put(akuma.getId(), akuma);
        }
        return mapa;
    }

    static Ataque mapear(ResultSet rs, Map<Integer, AkumaNoMi> akumas) throws SQLException {
        String funcao = rs.getString("funcao");
        int akumaId = rs.getInt("akuma_id");
        AkumaNoMi akuma = rs.wasNull() ? null : akumas.get(akumaId);
        Ataque ataque = new Ataque(rs.getString("nome"),
                TipoAtaque.valueOf(rs.getString("tipo")),
                rs.getInt("poder_base"), rs.getInt("precisao"),
                funcao == null ? null : Funcao.valueOf(funcao),
                akuma, rs.getString("descricao"));
        ataque.setId(rs.getInt("id"));
        return ataque;
    }
}
