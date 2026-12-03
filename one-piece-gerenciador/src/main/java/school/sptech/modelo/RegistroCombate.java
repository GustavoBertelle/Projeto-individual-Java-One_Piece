package school.sptech.modelo;

import java.time.LocalDateTime;

/** Linha do histórico de combates gravada no banco. */
public record RegistroCombate(Integer id, LocalDateTime dataHora, String equipeJogador,
                              String equipeInimiga, String vencedor, int rodadas, String registro) {
}
