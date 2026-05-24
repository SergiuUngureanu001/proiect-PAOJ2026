CREATE DATABASE IF NOT EXISTS banca_db CHARACTER SET utf8mb4 COLLATE utf8mb4_romanian_ci;
USE banca_db;

CREATE TABLE IF NOT EXISTS clienti (
    id                 INT          PRIMARY KEY,
    nume               VARCHAR(100) NOT NULL,
    prenume            VARCHAR(100) NOT NULL,
    cnp                VARCHAR(13)  UNIQUE NOT NULL,
    adresa             VARCHAR(255),
    numar_telefon      VARCHAR(20),
    data_inregistrare  DATE
);

CREATE TABLE IF NOT EXISTS angajati (
    id         INT          PRIMARY KEY,
    nume       VARCHAR(100) NOT NULL,
    prenume    VARCHAR(100) NOT NULL,
    cnp        VARCHAR(13)  UNIQUE NOT NULL,
    functie    VARCHAR(100),
    sucursala  VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS conturi (
    iban               VARCHAR(34)  PRIMARY KEY,
    tip                VARCHAR(20)  NOT NULL,
    sold               DOUBLE       NOT NULL DEFAULT 0,
    moneda             VARCHAR(10)  NOT NULL,
    data_deschiderii   DATE         NOT NULL,
    taxa_administrare  DOUBLE       DEFAULT 0,
    limita_overdraft   DOUBLE       DEFAULT 0,
    rata_dobanzii      DOUBLE       DEFAULT 0
);

CREATE TABLE IF NOT EXISTS carduri (
    numar_card    VARCHAR(20) PRIMARY KEY,
    data_expirare DATE        NOT NULL,
    pin           VARCHAR(10) NOT NULL,
    status        VARCHAR(10) NOT NULL,
    iban_cont     VARCHAR(34) NOT NULL,
    FOREIGN KEY (iban_cont) REFERENCES conturi(iban) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS tranzactii (
    id_tranzactie    INT         PRIMARY KEY,
    iban_sursa       VARCHAR(34) NOT NULL,
    iban_destinatie  VARCHAR(34) NOT NULL,
    suma             DOUBLE      NOT NULL,
    data             DATE        NOT NULL
);

CREATE TABLE IF NOT EXISTS audit (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    nume_actiune  VARCHAR(100) NOT NULL,
    timestamp     DATETIME     NOT NULL
);
