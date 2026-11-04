-- TPO:n taiteenalarakenne siirretään SisaltoViite-puuhun (vrt. eperusteet-amosaa). Taiteenalat, vaiheet,
-- opintokokonaisuudet ja taiteenalojen tekstikappaleet ovat puun solmuja; vanhat sisältötaulut jäävät solmujen
-- sisällöiksi ilman omaa hierarkiaa. Aiempi TPO-data on vain kehityshaaran testidataa, joten se poistetaan.

delete from tpo_opintokokonaisuus_tavoitealue;
delete from tpo_opintokokonaisuus_tavoitealue_aud;
delete from tpo_opintokokonaisuus;
delete from tpo_opintokokonaisuus_aud;
delete from tpo_taiteenala_vaihe_vapaatekstit;
delete from tpo_taiteenala_vaihe_vapaatekstit_aud;
delete from tpo_taiteenala_vaihe;
delete from tpo_taiteenala_vaihe_aud;
delete from tpo_taiteenala;
delete from tpo_taiteenala_aud;

alter table tpo_opintokokonaisuus drop column vaihe_id;
alter table tpo_opintokokonaisuus drop column opintokokonaisuudet_order;
alter table tpo_opintokokonaisuus_aud drop column vaihe_id;
alter table tpo_opintokokonaisuus_aud drop column opintokokonaisuudet_order;

alter table tpo_taiteenala_vaihe drop column taiteenala_id;
alter table tpo_taiteenala_vaihe drop column vaiheet_order;
alter table tpo_taiteenala_vaihe drop column perusteen_taiteenala_vaihe_id;
alter table tpo_taiteenala_vaihe drop column piilotettu;
alter table tpo_taiteenala_vaihe_aud drop column taiteenala_id;
alter table tpo_taiteenala_vaihe_aud drop column vaiheet_order;
alter table tpo_taiteenala_vaihe_aud drop column perusteen_taiteenala_vaihe_id;
alter table tpo_taiteenala_vaihe_aud drop column piilotettu;

alter table tpo_taiteenala drop column sisalto_id;
alter table tpo_taiteenala drop column taiteenalat_order;
alter table tpo_taiteenala drop column perusteen_taiteenala_id;
alter table tpo_taiteenala_aud drop column sisalto_id;
alter table tpo_taiteenala_aud drop column taiteenalat_order;
alter table tpo_taiteenala_aud drop column perusteen_taiteenala_id;

drop table tpo_sisalto;
drop table tpo_sisalto_aud;

create table sisaltoviite (
    id int8 not null,
    luoja varchar(255),
    luotu timestamp,
    muokattu timestamp,
    muokkaaja varchar(255),
    owner_id int8 not null,
    tyyppi varchar(255) not null,
    perusteen_osa_id int8,
    pakollinen boolean not null default false,
    piilotettu boolean not null default false,
    nayta_perusteen_teksti boolean not null default true,
    vanhempi_id int8,
    lapset_order int4,
    tekstikappale_id int8,
    taiteenala_id int8,
    vaihe_id int8,
    opintokokonaisuus_id int8,
    primary key (id)
);

create table sisaltoviite_aud (
    id int8 not null,
    rev int4 not null,
    revtype int2,
    revend int4,
    luoja varchar(255),
    luotu timestamp,
    muokattu timestamp,
    muokkaaja varchar(255),
    owner_id int8,
    tyyppi varchar(255),
    perusteen_osa_id int8,
    pakollinen boolean,
    piilotettu boolean,
    nayta_perusteen_teksti boolean,
    vanhempi_id int8,
    lapset_order int4,
    tekstikappale_id int8,
    taiteenala_id int8,
    vaihe_id int8,
    opintokokonaisuus_id int8,
    primary key (id, rev)
);

alter table sisaltoviite
    add constraint FK_sisaltoviite_owner foreign key (owner_id) references opetussuunnitelma;

alter table sisaltoviite
    add constraint FK_sisaltoviite_vanhempi foreign key (vanhempi_id) references sisaltoviite;

alter table sisaltoviite
    add constraint FK_sisaltoviite_tekstikappale foreign key (tekstikappale_id) references tekstikappale;

alter table sisaltoviite
    add constraint FK_sisaltoviite_taiteenala foreign key (taiteenala_id) references tpo_taiteenala;

alter table sisaltoviite
    add constraint FK_sisaltoviite_vaihe foreign key (vaihe_id) references tpo_taiteenala_vaihe;

alter table sisaltoviite
    add constraint FK_sisaltoviite_opintokokonaisuus foreign key (opintokokonaisuus_id) references tpo_opintokokonaisuus;

create index IX_sisaltoviite_owner on sisaltoviite (owner_id);
create index IX_sisaltoviite_vanhempi on sisaltoviite (vanhempi_id);
