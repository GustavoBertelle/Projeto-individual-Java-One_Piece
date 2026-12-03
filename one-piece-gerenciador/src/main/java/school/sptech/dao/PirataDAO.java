package school.sptech.dao;

import school.sptech.exceptions.AkumaJaEmUsoException;
import school.sptech.exceptions.BancoDadosException;
import school.sptech.modelo.AkumaNoMi;
import school.sptech.modelo.Ataque;
import school.sptech.modelo.Capitao;
import school.sptech.modelo.Combatente;
import school.sptech.modelo.Funcao;
import school.sptech.modelo.Medico;
import school.sptech.modelo.Navegador;
import school.sptech.modelo.Pirata;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PirataDAO {
    private final AtaqueDAO ataqueDAO = new AtaqueDAO();

    // ---------- escrita ----------

    public Pirata inserir(Pirata pirata) {
        String sql = "INSERT INTO pirata (funcao, nome, nome_pirata, tripulacao, vitorias, "
                + "recompensa_base, atributo_1, atributo_2, akuma_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = ConexaoBanco.abrir()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                preencher(ps, pirata);
                ps.executeUpdate();
                try (ResultSet chaves = ps.getGeneratedKeys()) {
                    if (chaves.next()) {
                        pirata.setId(chaves.getInt(1));
                    }
                }
                gravarAtaques(c, pirata);
                c.commit();
                return pirata;
            } catch (SQLException e) {
                c.rollback();
                throw traduzir(e, "salvar o pirata");
            }
        } catch (SQLException e) {
            throw new BancoDadosException("Erro ao salvar o pirata: " + e.getMessage(), e);
        }
    }

    public void atualizar(Pirata pirata) {
        String sql = "UPDATE pirata SET funcao = ?, nome = ?, nome_pirata = ?, tripulacao = ?, vitorias = ?, "
                + "recompensa_base = ?, atributo_1 = ?, atributo_2 = ?, akuma_id = ? WHERE id = ?";
        try (Connection c = ConexaoBanco.abrir()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                preencher(ps, pirata);
                ps.setInt(10, pirata.getId());
                ps.executeUpdate();
                gravarAtaques(c, pirata);
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw traduzir(e, "atualizar o pirata");
            }
        } catch (SQLException e) {
            throw new BancoDadosException("Erro ao atualizar o pirata: " + e.getMessage(), e);
        }
    }

    public void remover(int id) {
        try (Connection c = ConexaoBanco.abrir();
             PreparedStatement ps = c.prepareStatement("DELETE FROM pirata WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new BancoDadosException("Erro ao remover o pirata: " + e.getMessage(), e);
        }
    }

    // ---------- leitura ----------

    public List<Pirata> listarTodos() {
        Map<Integer, AkumaNoMi> akumas = ataqueDAO.mapaDeAkumas();
        Map<Integer, Ataque> ataques = new HashMap<>();
        for (Ataque ataque : ataqueDAO.listarTodos()) {
            ataques.put(ataque.getId(), ataque);
        }
        try (Connection c = ConexaoBanco.abrir()) {
            Map<Integer, List<Ataque>> ataquesPorPirata = new HashMap<>();
            try (Statement st = c.createStatement();
                 ResultSet rs = st.executeQuery("SELECT pirata_id, ataque_id FROM pirata_ataque ORDER BY ataque_id")) {
                while (rs.next()) {
                    ataquesPorPirata.computeIfAbsent(rs.getInt("pirata_id"), k -> new ArrayList<>())
                            .add(ataques.get(rs.getInt("ataque_id")));
                }
            }
            List<Pirata> lista = new ArrayList<>();
            try (Statement st = c.createStatement();
                 ResultSet rs = st.executeQuery("SELECT * FROM pirata ORDER BY nome_pirata")) {
                while (rs.next()) {
                    Pirata pirata = criar(rs);
                    int akumaId = rs.getInt("akuma_id");
                    if (!rs.wasNull()) {
                        pirata.setAkumaNoMi(akumas.get(akumaId));
                    }
                    pirata.definirAtaques(ataquesPorPirata.getOrDefault(pirata.getId(), new ArrayList<>()));
                    lista.add(pirata);
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new BancoDadosException("Erro ao listar os piratas: " + e.getMessage(), e);
        }
    }

    public Pirata buscarPorNomePirata(String nomePirata) {
        for (Pirata pirata : listarTodos()) {
            if (pirata.getNomePirata().equalsIgnoreCase(nomePirata.trim())) {
                return pirata;
            }
        }
        return null;
    }

    /** True se outro pirata (diferente de ignorarId) já usa esse nome de pirata. */
    public boolean existeNomePirata(String nomePirata, Integer ignorarId) {
        String sql = "SELECT COUNT(*) FROM pirata WHERE LOWER(nome_pirata) = LOWER(?) AND id <> ?";
        try (Connection c = ConexaoBanco.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nomePirata.trim());
            ps.setInt(2, ignorarId == null ? -1 : ignorarId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new BancoDadosException("Erro ao verificar o nome de pirata: " + e.getMessage(), e);
        }
    }

    public int contar() {
        try (Connection c = ConexaoBanco.abrir();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM pirata")) {
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            throw new BancoDadosException("Erro ao contar piratas: " + e.getMessage(), e);
        }
    }

    // ---------- apoio ----------

    private void preencher(PreparedStatement ps, Pirata p) throws SQLException {
        ps.setString(1, p.getFuncao().name());
        ps.setString(2, p.getNome());
        ps.setString(3, p.getNomePirata());
        ps.setString(4, p.getTripulacao());
        ps.setInt(5, p.getVitorias());
        ps.setDouble(6, p.getRecompensaBase());
        double[] atributos = atributosDe(p);
        ps.setDouble(7, atributos[0]);
        ps.setDouble(8, atributos[1]);
        if (p.getAkumaNoMi() == null) {
            ps.setNull(9, java.sql.Types.INTEGER);
        } else {
            ps.setInt(9, p.getAkumaNoMi().getId());
        }
    }

    private void gravarAtaques(Connection c, Pirata p) throws SQLException {
        try (PreparedStatement apagar = c.prepareStatement("DELETE FROM pirata_ataque WHERE pirata_id = ?")) {
            apagar.setInt(1, p.getId());
            apagar.executeUpdate();
        }
        try (PreparedStatement inserir = c.prepareStatement(
                "INSERT INTO pirata_ataque (pirata_id, ataque_id) VALUES (?, ?)")) {
            for (Ataque ataque : p.getAtaques()) {
                inserir.setInt(1, p.getId());
                inserir.setInt(2, ataque.getId());
                inserir.executeUpdate();
            }
        }
    }

    private static double[] atributosDe(Pirata p) {
        return switch (p.getFuncao()) {
            case CAPITAO -> new double[]{((Capitao) p).getQtdTripulantes(), ((Capitao) p).getIlhasConquistadas()};
            case COMBATENTE -> new double[]{((Combatente) p).getForca(), ((Combatente) p).getTecnicas()};
            case NAVEGADOR -> new double[]{((Navegador) p).getRotasDescobertas(), ((Navegador) p).getClimasDominados()};
            case MEDICO -> new double[]{((Medico) p).getCurasRealizadas(), ((Medico) p).getDoencasTratadas()};
        };
    }

    private static Pirata criar(ResultSet rs) throws SQLException {
        Funcao funcao = Funcao.valueOf(rs.getString("funcao"));
        String nome = rs.getString("nome");
        String nomePirata = rs.getString("nome_pirata");
        String tripulacao = rs.getString("tripulacao");
        int vitorias = rs.getInt("vitorias");
        double recompensa = rs.getDouble("recompensa_base");
        double a1 = rs.getDouble("atributo_1");
        double a2 = rs.getDouble("atributo_2");
        Pirata pirata = switch (funcao) {
            case CAPITAO -> new Capitao(nome, nomePirata, tripulacao, vitorias, recompensa, (int) a1, (int) a2);
            case COMBATENTE -> new Combatente(nome, nomePirata, tripulacao, vitorias, recompensa, a1, (int) a2);
            case NAVEGADOR -> new Navegador(nome, nomePirata, tripulacao, vitorias, recompensa, (int) a1, (int) a2);
            case MEDICO -> new Medico(nome, nomePirata, tripulacao, vitorias, recompensa, (int) a1, (int) a2);
        };
        pirata.setId(rs.getInt("id"));
        return pirata;
    }

    private RuntimeException traduzir(SQLException e, String acao) {
        String estado = e.getSQLState();
        String msg = e.getMessage() == null ? "" : e.getMessage().toLowerCase();
        if (estado != null && estado.startsWith("23") && msg.contains("akuma_id")) {
            return new AkumaJaEmUsoException("Essa Akuma no Mi já pertence a outro pirata.");
        }
        return new BancoDadosException("Erro ao " + acao + ": " + e.getMessage(), e);
    }
}
