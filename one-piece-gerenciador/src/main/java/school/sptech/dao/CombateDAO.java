package school.sptech.dao;

import school.sptech.exceptions.BancoDadosException;
import school.sptech.modelo.RegistroCombate;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CombateDAO {

    public RegistroCombate registrar(String equipeJogador, String equipeInimiga,
                                     String vencedor, int rodadas, String registro) {
        String sql = "INSERT INTO combate (data_hora, equipe_jogador, equipe_inimiga, vencedor, rodadas, registro) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        LocalDateTime agora = LocalDateTime.now();
        try (Connection c = ConexaoBanco.abrir();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setTimestamp(1, Timestamp.valueOf(agora));
            ps.setString(2, equipeJogador);
            ps.setString(3, equipeInimiga);
            ps.setString(4, vencedor);
            ps.setInt(5, rodadas);
            ps.setString(6, registro);
            ps.executeUpdate();
            Integer id = null;
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (chaves.next()) {
                    id = chaves.getInt(1);
                }
            }
            return new RegistroCombate(id, agora, equipeJogador, equipeInimiga, vencedor, rodadas, registro);
        } catch (SQLException e) {
            throw new BancoDadosException("Erro ao gravar o combate: " + e.getMessage(), e);
        }
    }

    public List<RegistroCombate> listar() {
        List<RegistroCombate> lista = new ArrayList<>();
        try (Connection c = ConexaoBanco.abrir();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM combate ORDER BY data_hora DESC, id DESC")) {
            while (rs.next()) {
                lista.add(new RegistroCombate(rs.getInt("id"),
                        rs.getTimestamp("data_hora").toLocalDateTime(),
                        rs.getString("equipe_jogador"), rs.getString("equipe_inimiga"),
                        rs.getString("vencedor"), rs.getInt("rodadas"), rs.getString("registro")));
            }
            return lista;
        } catch (SQLException e) {
            throw new BancoDadosException("Erro ao listar os combates: " + e.getMessage(), e);
        }
    }
}
