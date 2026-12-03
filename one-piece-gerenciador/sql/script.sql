-- Script de criação das tabelas do banco onePiece (MySQL 8)
-- Rode inteiro no MySQL Workbench (ou: mysql -u root -p < sql/script.sql).
-- Não apaga nada: só cria o que ainda não existe.
-- O programa também executa o schema.sql sozinho ao abrir.

CREATE DATABASE IF NOT EXISTS onePiece CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE onePiece;


CREATE TABLE IF NOT EXISTS akuma_no_mi (
    id          INT          PRIMARY KEY AUTO_INCREMENT,
    nome        VARCHAR(80)  NOT NULL UNIQUE,
    tipo        VARCHAR(20)  NOT NULL,            -- PARAMECIA, ZOAN ou LOGIA
    descricao   VARCHAR(255),
    bonus_poder INT          NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS ataque (
    id          INT          PRIMARY KEY AUTO_INCREMENT,
    nome        VARCHAR(80)  NOT NULL UNIQUE,
    tipo        VARCHAR(10)  NOT NULL,            -- DANO ou CURA
    poder_base  INT          NOT NULL,
    precisao    INT          NOT NULL,
    funcao      VARCHAR(20),                      -- NULL = qualquer função
    akuma_id    INT,                              -- preenchido = golpe exclusivo da fruta
    descricao   VARCHAR(255),
    FOREIGN KEY (akuma_id) REFERENCES akuma_no_mi (id)
);

CREATE TABLE IF NOT EXISTS pirata (
    id              INT          PRIMARY KEY AUTO_INCREMENT,
    funcao          VARCHAR(20)  NOT NULL,        -- CAPITAO, COMBATENTE, NAVEGADOR ou MEDICO
    nome            VARCHAR(100) NOT NULL,
    nome_pirata     VARCHAR(100) NOT NULL UNIQUE,
    tripulacao      VARCHAR(100) NOT NULL,
    vitorias        INT          NOT NULL,
    recompensa_base DOUBLE       NOT NULL,
    atributo_1      DOUBLE       NOT NULL,        -- tripulantes | força | rotas | curas
    atributo_2      DOUBLE       NOT NULL,        -- ilhas | técnicas | climas | doenças
    akuma_id        INT          UNIQUE,          -- uma fruta só pode ter um dono
    FOREIGN KEY (akuma_id) REFERENCES akuma_no_mi (id)
);

CREATE TABLE IF NOT EXISTS pirata_ataque (
    pirata_id INT NOT NULL,
    ataque_id INT NOT NULL,
    PRIMARY KEY (pirata_id, ataque_id),
    FOREIGN KEY (pirata_id) REFERENCES pirata (id) ON DELETE CASCADE,
    FOREIGN KEY (ataque_id) REFERENCES ataque (id)
);

CREATE TABLE IF NOT EXISTS combate (
    id              INT          PRIMARY KEY AUTO_INCREMENT,
    data_hora       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    equipe_jogador  VARCHAR(255) NOT NULL,
    equipe_inimiga  VARCHAR(255) NOT NULL,
    vencedor        VARCHAR(255) NOT NULL,
    rodadas         INT          NOT NULL,
    registro        TEXT
);
