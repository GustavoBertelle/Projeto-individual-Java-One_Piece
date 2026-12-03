package school.sptech.dao;

import school.sptech.modelo.AkumaNoMi;
import school.sptech.modelo.Ataque;
import school.sptech.modelo.Capitao;
import school.sptech.modelo.Combatente;
import school.sptech.modelo.Funcao;
import school.sptech.modelo.Medico;
import school.sptech.modelo.Navegador;
import school.sptech.modelo.Pirata;
import school.sptech.modelo.TipoAkuma;
import school.sptech.modelo.TipoAtaque;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Dados de exemplo gravados no banco na primeira execução (frutas, golpes e piratas). */
public final class CargaInicial {
    private static final String STRAW = "Piratas do Chapéu de Palha";
    private static final String BARBA = "Piratas do Barba Branca";

    private final AkumaDAO akumaDAO = new AkumaDAO();
    private final AtaqueDAO ataqueDAO = new AtaqueDAO();
    private final PirataDAO pirataDAO = new PirataDAO();
    private final Map<String, AkumaNoMi> akumas = new HashMap<>();
    private final Map<String, Ataque> ataques = new HashMap<>();

    public static void executarSePrimeiraVez() {
        new CargaInicial().executar();
    }

    private void executar() {
        if (akumaDAO.contar() == 0 && ataqueDAO.contar() == 0) {
            carregarAkumas();
            carregarAtaques();
            if (pirataDAO.contar() == 0) {
                carregarPiratas();
            }
        }
    }

    // ---------- Akuma no Mi ----------

    private void akuma(String nome, TipoAkuma tipo, int bonus, String descricao) {
        akumas.put(nome, akumaDAO.inserir(new AkumaNoMi(nome, tipo, descricao, bonus)));
    }

    private void carregarAkumas() {
        akuma("Gomu Gomu no Mi", TipoAkuma.PARAMECIA, 20, "Transforma o corpo em borracha.");
        akuma("Hito Hito no Mi", TipoAkuma.ZOAN, 15, "Dá forma humana e inteligência a um animal.");
        akuma("Mera Mera no Mi", TipoAkuma.LOGIA, 30, "Cria, controla e se transforma em fogo.");
        akuma("Ope Ope no Mi", TipoAkuma.PARAMECIA, 35, "Cria uma sala onde o usuário manipula tudo.");
        akuma("Hana Hana no Mi", TipoAkuma.PARAMECIA, 18, "Faz brotar partes do corpo em qualquer superfície.");
        akuma("Gura Gura no Mi", TipoAkuma.PARAMECIA, 45, "Gera terremotos com os punhos.");
        akuma("Tori Tori no Mi, Modelo: Fênix", TipoAkuma.ZOAN, 35, "Transforma em fênix com chamas regeneradoras.");
        akuma("Hie Hie no Mi", TipoAkuma.LOGIA, 32, "Cria e se transforma em gelo.");
        akuma("Yomi Yomi no Mi", TipoAkuma.PARAMECIA, 12, "Concede uma segunda vida ao usuário.");
        akuma("Suna Suna no Mi", TipoAkuma.LOGIA, 25, "Controla e se transforma em areia.");
        akuma("Goro Goro no Mi", TipoAkuma.LOGIA, 35, "Gera e se transforma em eletricidade.");
        akuma("Magu Magu no Mi", TipoAkuma.LOGIA, 40, "Cria e se transforma em magma.");
    }

    // ---------- Ataques ----------

    private void ataque(String nome, TipoAtaque tipo, int poder, int precisao,
                        Funcao funcao, String fruta, String descricao) {
        AkumaNoMi akuma = fruta == null ? null : akumas.get(fruta);
        ataques.put(nome, ataqueDAO.inserir(new Ataque(nome, tipo, poder, precisao, funcao, akuma, descricao)));
    }

    private void livre(String nome, int poder, int precisao, String descricao) {
        ataque(nome, TipoAtaque.DANO, poder, precisao, null, null, descricao);
    }

    private void daFuncao(Funcao f, String nome, TipoAtaque tipo, int poder, int precisao, String descricao) {
        ataque(nome, tipo, poder, precisao, f, null, descricao);
    }

    private void dano(String fruta, String nome, int poder, int precisao, String descricao) {
        ataque(nome, TipoAtaque.DANO, poder, precisao, null, fruta, descricao);
    }

    private void carregarAtaques() {
        livre("Soco Reforçado", 25, 95, "Um soco coberto de Haki.");
        livre("Chute Rápido", 20, 100, "Chute veloz que dificilmente erra.");

        daFuncao(Funcao.CAPITAO, "Haki do Rei", TipoAtaque.DANO, 42, 85, "Onda de vontade que esmaga o inimigo.");
        daFuncao(Funcao.CAPITAO, "Investida Pirata", TipoAtaque.DANO, 35, 90, "O capitão avança à frente da tripulação.");
        daFuncao(Funcao.CAPITAO, "Corte do Imperador", TipoAtaque.DANO, 50, 85, "Golpe de capitão veterano.");

        daFuncao(Funcao.COMBATENTE, "Oni Giri", TipoAtaque.DANO, 45, 85, "Corte triplo com três espadas.");
        daFuncao(Funcao.COMBATENTE, "Tatsu Maki", TipoAtaque.DANO, 35, 95, "Giro de espadas que cria um redemoinho.");
        daFuncao(Funcao.COMBATENTE, "Corte Veloz", TipoAtaque.DANO, 28, 100, "Corte rápido e preciso.");
        daFuncao(Funcao.COMBATENTE, "Diable Jambe", TipoAtaque.DANO, 40, 90, "Chute com a perna em chamas.");
        daFuncao(Funcao.COMBATENTE, "Estilingue Explosivo", TipoAtaque.DANO, 30, 95, "Projétil explosivo à distância.");

        daFuncao(Funcao.NAVEGADOR, "Trovão do Clima-Tact", TipoAtaque.DANO, 38, 90, "Invoca um raio sobre o alvo.");
        daFuncao(Funcao.NAVEGADOR, "Cool Ball", TipoAtaque.DANO, 30, 95, "Esfera de ar gelado.");
        daFuncao(Funcao.NAVEGADOR, "Miragem", TipoAtaque.DANO, 25, 100, "Ilusão que confunde e fere o alvo.");

        daFuncao(Funcao.MEDICO, "Primeiros Socorros", TipoAtaque.CURA, 40, 100, "Curativo rápido em um aliado.");
        daFuncao(Funcao.MEDICO, "Tratamento Intensivo", TipoAtaque.CURA, 70, 80, "Cura forte, mas delicada.");
        daFuncao(Funcao.MEDICO, "Bisturi Certeiro", TipoAtaque.DANO, 30, 95, "Corte cirúrgico.");
        daFuncao(Funcao.MEDICO, "Concerto Pesado", TipoAtaque.DANO, 35, 90, "Pancada com martelo de enfermaria.");

        String gomu = "Gomu Gomu no Mi";
        dano(gomu, "Gomu Gomu no Pistol", 38, 95, "Soco esticado de longo alcance.");
        dano(gomu, "Gomu Gomu no Gatling", 50, 80, "Rajada de socos de borracha.");
        dano(gomu, "Gear Second: Jet Bazooka", 60, 75, "Palmada dupla em alta velocidade.");

        String hito = "Hito Hito no Mi";
        dano(hito, "Heavy Point", 45, 90, "Forma robusta e golpe pesado.");
        dano(hito, "Monster Point", 65, 70, "Forma gigante, muito forte e imprecisa.");

        String mera = "Mera Mera no Mi";
        dano(mera, "Hiken", 55, 85, "Punho de fogo.");
        dano(mera, "Pilar de Fogo", 40, 95, "Coluna de chamas.");

        String ope = "Ope Ope no Mi";
        dano(ope, "Room: Shambles", 45, 90, "Troca de lugar e ataque surpresa.");
        dano(ope, "Gamma Knife", 60, 75, "Dano interno direto.");
        ataque("Transplante Vital", TipoAtaque.CURA, 60, 90, null, ope, "Recompõe o corpo de um aliado.");

        String hana = "Hana Hana no Mi";
        dano(hana, "Cien Fleur", 35, 95, "Muitos braços atacam ao mesmo tempo.");
        dano(hana, "Gigantesca Mano", 50, 80, "Braço gigante que esmaga o alvo.");

        String gura = "Gura Gura no Mi";
        dano(gura, "Terremoto", 70, 75, "Abala o ar e o chão.");
        dano(gura, "Onda de Choque", 50, 85, "Vibração concentrada.");

        String fenix = "Tori Tori no Mi, Modelo: Fênix";
        ataque("Chamas da Regeneração", TipoAtaque.CURA, 50, 95, null, fenix, "Chamas azuis que curam um aliado.");
        dano(fenix, "Garra de Fênix", 40, 90, "Ataque em voo com garras flamejantes.");

        String hie = "Hie Hie no Mi";
        dano(hie, "Ice Time", 45, 90, "Congela o campo de batalha.");
        dano(hie, "Bico de Faisão", 55, 85, "Lança de gelo.");

        String yomi = "Yomi Yomi no Mi";
        dano(yomi, "Soul Solid", 38, 95, "Corte gelado de alma.");
        dano(yomi, "Corte Fantasma", 30, 95, "Golpe de espada de espírito.");

        String suna = "Suna Suna no Mi";
        dano(suna, "Desert Spada", 48, 88, "Lâmina de areia seca.");
        dano(suna, "Sables", 35, 95, "Onda de areia.");

        String goro = "Goro Goro no Mi";
        dano(goro, "El Thor", 65, 75, "Descarga elétrica devastadora.");
        dano(goro, "Raio Sagrado", 45, 90, "Raio direcionado.");

        String magu = "Magu Magu no Mi";
        dano(magu, "Dai Funka", 70, 75, "Punho de magma gigante.");
        dano(magu, "Meigo", 50, 90, "Soco de magma.");
    }

    // ---------- Piratas ----------

    private void salvar(Pirata pirata, String fruta, String... nomesDeAtaques) {
        if (fruta != null) {
            pirata.setAkumaNoMi(akumas.get(fruta));
        }
        List<Ataque> lista = new ArrayList<>();
        for (String nome : nomesDeAtaques) {
            lista.add(ataques.get(nome));
        }
        pirata.definirAtaques(lista);
        pirataDAO.inserir(pirata);
    }

    private void carregarPiratas() {
        salvar(new Capitao("Monkey D. Luffy", "Chapéu de Palha", STRAW, 10, 5_000_000.0, 10, 5),
                "Gomu Gomu no Mi", "Gomu Gomu no Pistol", "Gomu Gomu no Gatling",
                "Gear Second: Jet Bazooka", "Haki do Rei");
        salvar(new Combatente("Roronoa Zoro", "Caçador de Piratas", STRAW, 8, 3_000_000.0, 80.0, 10),
                null, "Oni Giri", "Tatsu Maki", "Corte Veloz", "Chute Rápido");
        salvar(new Navegador("Nami", "Gata Ladra", STRAW, 4, 2_000_000.0, 5, 3),
                null, "Trovão do Clima-Tact", "Cool Ball", "Miragem", "Soco Reforçado");
        salvar(new Medico("Tony Tony Chopper", "Amante de Algodão-Doce", STRAW, 3, 1_000_000.0, 20, 5),
                "Hito Hito no Mi", "Primeiros Socorros", "Tratamento Intensivo", "Heavy Point", "Monster Point");
        salvar(new Combatente("Vinsmoke Sanji", "Perna Negra", STRAW, 7, 2_500_000.0, 75.0, 9),
                null, "Diable Jambe", "Chute Rápido", "Corte Veloz", "Soco Reforçado");
        salvar(new Combatente("Usopp", "Rei dos Atiradores", STRAW, 5, 1_500_000.0, 45.0, 8),
                null, "Estilingue Explosivo", "Soco Reforçado", "Chute Rápido");
        salvar(new Combatente("Nico Robin", "Criança Demônio", STRAW, 6, 2_000_000.0, 55.0, 8),
                "Hana Hana no Mi", "Cien Fleur", "Gigantesca Mano", "Chute Rápido");
        salvar(new Combatente("Brook", "Rei das Almas", STRAW, 5, 1_500_000.0, 50.0, 7),
                "Yomi Yomi no Mi", "Soul Solid", "Corte Fantasma", "Corte Veloz");

        salvar(new Medico("Trafalgar D. Water Law", "Cirurgião da Morte", "Piratas Heart", 7, 3_000_000.0, 25, 12),
                "Ope Ope no Mi", "Room: Shambles", "Gamma Knife", "Transplante Vital", "Bisturi Certeiro");
        salvar(new Capitao("Edward Newgate", "Barba Branca", BARBA, 20, 10_000_000.0, 30, 10),
                "Gura Gura no Mi", "Terremoto", "Onda de Choque", "Haki do Rei", "Soco Reforçado");
        salvar(new Combatente("Portgas D. Ace", "Punho de Fogo", BARBA, 9, 4_000_000.0, 85.0, 9),
                "Mera Mera no Mi", "Hiken", "Pilar de Fogo", "Soco Reforçado", "Chute Rápido");
        salvar(new Medico("Marco", "A Fênix", BARBA, 12, 3_500_000.0, 20, 6),
                "Tori Tori no Mi, Modelo: Fênix", "Chamas da Regeneração", "Garra de Fênix",
                "Soco Reforçado", "Chute Rápido");
        salvar(new Capitao("Sir Crocodile", "Mr. 0", "Baroque Works", 9, 4_000_000.0, 20, 5),
                "Suna Suna no Mi", "Desert Spada", "Sables", "Haki do Rei", "Investida Pirata");
        salvar(new Capitao("Enel", "Deus de Skypiea", "Exército de Skypiea", 8, 3_500_000.0, 15, 4),
                "Goro Goro no Mi", "El Thor", "Raio Sagrado", "Soco Reforçado", "Investida Pirata");
        salvar(new Combatente("Sakazuki", "Cão Vermelho", "Marinha", 15, 5_000_000.0, 90.0, 12),
                "Magu Magu no Mi", "Dai Funka", "Meigo", "Soco Reforçado", "Chute Rápido");
        salvar(new Capitao("Shanks", "Ruivo", "Piratas Ruivos", 18, 8_000_000.0, 25, 8),
                null, "Corte do Imperador", "Haki do Rei", "Investida Pirata", "Soco Reforçado");
    }
}
