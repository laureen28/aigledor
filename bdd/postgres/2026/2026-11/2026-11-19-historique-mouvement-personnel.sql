BEGIN;

DO $migration$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = current_schema()
          AND table_name = 'paie_avancement'
          AND column_name = 'iddepartement'
    ) THEN
        ALTER TABLE paie_avancement ADD COLUMN iddepartement VARCHAR(50);
    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = current_schema()
          AND table_name = 'paie_avancement'
          AND column_name = 'idmagasin'
    ) THEN
        ALTER TABLE paie_avancement ADD COLUMN idmagasin VARCHAR(100);
    END IF;
END;
$migration$;

CREATE TABLE IF NOT EXISTS paie_historique_personnel
(
    id VARCHAR(50) NOT NULL,
    idpersonnel VARCHAR(50) NOT NULL,
    typemouvement VARCHAR(30) NOT NULL,
    dateeffet DATE NOT NULL,
    idfonctionancienne VARCHAR(50),
    idfonctionnouvelle VARCHAR(50),
    iddepartementancien VARCHAR(50),
    iddepartementnouveau VARCHAR(50),
    idmagasinancien VARCHAR(100),
    idmagasinnouveau VARCHAR(100),
    directionancienne VARCHAR(50),
    directionnouvelle VARCHAR(50),
    serviceancien VARCHAR(50),
    servicenouveau VARCHAR(50),
    motif VARCHAR(255),
    refdecision VARCHAR(255),
    sourcetype VARCHAR(30) NOT NULL,
    sourceid VARCHAR(100) NOT NULL,
    iduser VARCHAR(50),
    datesaisie DATE NOT NULL,
    CONSTRAINT paie_hist_personnel_pk PRIMARY KEY (id),
    CONSTRAINT paie_hist_personnel_source_uk UNIQUE (sourcetype, sourceid)
);

CREATE SEQUENCE IF NOT EXISTS seq_paie_hist_pers
    START WITH 1
    INCREMENT BY 1
    CACHE 20;

CREATE OR REPLACE FUNCTION get_seq_paie_hist_pers()
RETURNS BIGINT
LANGUAGE SQL
AS $function$
    SELECT nextval('seq_paie_hist_pers'::regclass);
$function$;

CREATE OR REPLACE VIEW paie_historique_personnel_lib AS
WITH historique AS
(
    SELECT h.*,
           LEAD(h.dateeffet) OVER
               (PARTITION BY h.idpersonnel
                ORDER BY h.dateeffet, SUBSTRING(h.id FROM 4)::BIGINT) AS dateeffetsuivante
    FROM paie_historique_personnel h
)
SELECT h.id,
       h.idpersonnel,
       pi.matricule,
       lp.nom,
       lp.prenom,
       h.typemouvement,
       h.dateeffet,
       CASE
           WHEN h.typemouvement = 'DEBAUCHE' THEN h.dateeffet
           WHEN h.dateeffetsuivante IS NULL THEN NULL
           WHEN h.dateeffetsuivante <= h.dateeffet THEN h.dateeffet
           ELSE h.dateeffetsuivante - 1
       END AS datefin,
       h.idfonctionancienne,
       fa.val AS fonctionancienne,
       h.idfonctionnouvelle,
       fn.val AS fonctionnouvelle,
       h.iddepartementancien,
       da.val AS departementancien,
       h.iddepartementnouveau,
       dn.val AS departementnouveau,
       h.idmagasinancien,
       ma.val AS magasinancien,
       h.idmagasinnouveau,
       mn.val AS magasinnouveau,
       h.directionancienne,
       dira.val AS directionancienneval,
       h.directionnouvelle,
       dirn.val AS directionnouvelleval,
       sa.libelle AS serviceancien,
       sn.libelle AS servicenouveau,
       h.motif,
       h.refdecision
FROM historique h
LEFT JOIN paie_info_personnel pi ON pi.id = h.idpersonnel
LEFT JOIN log_personnel lp ON lp.id = h.idpersonnel
LEFT JOIN paie_fonction fa ON fa.id = h.idfonctionancienne
LEFT JOIN paie_fonction fn ON fn.id = h.idfonctionnouvelle
LEFT JOIN departement da ON da.id = h.iddepartementancien
LEFT JOIN departement dn ON dn.id = h.iddepartementnouveau
LEFT JOIN magasinlib ma ON ma.id = h.idmagasinancien
LEFT JOIN magasinlib mn ON mn.id = h.idmagasinnouveau
LEFT JOIN log_direction dira ON dira.id = h.directionancienne
LEFT JOIN log_direction dirn ON dirn.id = h.directionnouvelle
LEFT JOIN log_service sa ON sa.id = h.serviceancien
LEFT JOIN log_service sn ON sn.id = h.servicenouveau;

COMMIT;

-- 1. Insertion du menu
INSERT INTO public.menudynamique (id, libelle, icone, href, rang, niveau, id_pere)
VALUES (
    'MENDYN_CAHEBDO_01', 
    'CA Hebdomadaire', 
    'bar_chart', 
    'module.jsp?but=vente/analyse/cahebdo.jsp', 
    10, 
    3, 
    'MNDN000000010'
)
ON CONFLICT (id) DO UPDATE SET
    libelle = EXCLUDED.libelle,
    icone = EXCLUDED.icone,
    href = EXCLUDED.href,
    rang = EXCLUDED.rang,
    niveau = EXCLUDED.niveau,
    id_pere = EXCLUDED.id_pere;

-- 2. Attribution du menu à tous les utilisateurs (pour qu'il soit visible)
INSERT INTO public.usermenu (id, idmenu, refuser, idrole, interdit)
VALUES (
    'UMCAHEBDO01', 
    'MENDYN_CAHEBDO_01', 
    '*', 
    NULL, 
    0
)
ON CONFLICT (id) DO UPDATE SET
    idmenu = EXCLUDED.idmenu,
    refuser = EXCLUDED.refuser,
    idrole = EXCLUDED.idrole,
    interdit = EXCLUDED.interdit;
