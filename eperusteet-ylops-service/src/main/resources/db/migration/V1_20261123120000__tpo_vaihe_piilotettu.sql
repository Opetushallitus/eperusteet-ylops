alter table tpo_taiteenala_vaihe
    add column piilotettu boolean not null default false;

alter table tpo_taiteenala_vaihe_aud
    add column piilotettu boolean;
