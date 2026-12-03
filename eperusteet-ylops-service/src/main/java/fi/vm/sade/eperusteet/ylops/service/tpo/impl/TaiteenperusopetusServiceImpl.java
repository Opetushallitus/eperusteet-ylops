package fi.vm.sade.eperusteet.ylops.service.tpo.impl;

import fi.vm.sade.eperusteet.ylops.domain.HistoriaTapahtumaAuditointitiedoilla;
import fi.vm.sade.eperusteet.ylops.domain.MuokkausTapahtuma;
import fi.vm.sade.eperusteet.ylops.domain.Tila;
import fi.vm.sade.eperusteet.ylops.domain.oppiaine.VapaatekstiPaikallinentarkennus;
import fi.vm.sade.eperusteet.ylops.domain.ops.Opetussuunnitelma;
import fi.vm.sade.eperusteet.ylops.domain.sisalto.SisaltoTyyppi;
import fi.vm.sade.eperusteet.ylops.domain.sisalto.SisaltoViite;
import fi.vm.sade.eperusteet.ylops.domain.teksti.LokalisoituTeksti;
import fi.vm.sade.eperusteet.ylops.domain.teksti.TekstiKappale;
import fi.vm.sade.eperusteet.ylops.domain.tpo.TaiteenOpintokokonaisuus;
import fi.vm.sade.eperusteet.ylops.domain.tpo.Taiteenala;
import fi.vm.sade.eperusteet.ylops.domain.tpo.TaiteenalanVaihe;
import fi.vm.sade.eperusteet.ylops.domain.tpo.TavoitealueValinta;
import fi.vm.sade.eperusteet.ylops.dto.RevisionKayttajaDto;
import fi.vm.sade.eperusteet.ylops.dto.kayttaja.KayttajanTietoDto;
import fi.vm.sade.eperusteet.ylops.dto.ops.VapaatekstiPaikallinentarkennusDto;
import fi.vm.sade.eperusteet.ylops.dto.peruste.PerusteDto;
import fi.vm.sade.eperusteet.ylops.dto.peruste.TPOOpetuksenSisaltoDto;
import fi.vm.sade.eperusteet.ylops.dto.peruste.aipe.PerusteKevytTekstiKappaleDto;
import fi.vm.sade.eperusteet.ylops.dto.peruste.tpo.PerusteTavoiteAlueDto;
import fi.vm.sade.eperusteet.ylops.dto.peruste.tpo.TpoPerusteenTaiteenalaDto;
import fi.vm.sade.eperusteet.ylops.dto.peruste.tpo.TpoPerusteenTaiteenalaVaiheDto;
import fi.vm.sade.eperusteet.ylops.dto.peruste.tpo.TpoSisaltoViiteDto;
import fi.vm.sade.eperusteet.ylops.dto.sisalto.SisaltoViiteExportDto;
import fi.vm.sade.eperusteet.ylops.dto.sisalto.SisaltoViiteKevytDto;
import fi.vm.sade.eperusteet.ylops.dto.teksti.LokalisoituTekstiDto;
import fi.vm.sade.eperusteet.ylops.dto.teksti.TekstiKappaleDto;
import fi.vm.sade.eperusteet.ylops.dto.tpo.TaiteenOpintokokonaisuusDto;
import fi.vm.sade.eperusteet.ylops.dto.tpo.TaiteenOpintokokonaisuusKevytDto;
import fi.vm.sade.eperusteet.ylops.dto.tpo.TaiteenalaDto;
import fi.vm.sade.eperusteet.ylops.dto.tpo.TaiteenalaKevytDto;
import fi.vm.sade.eperusteet.ylops.dto.tpo.TaiteenalanVaiheDto;
import fi.vm.sade.eperusteet.ylops.dto.tpo.TaiteenalanVaiheKevytDto;
import fi.vm.sade.eperusteet.ylops.dto.tpo.TavoitealueValintaDto;
import fi.vm.sade.eperusteet.ylops.dto.tpo.TpoTekstikappaleDto;
import fi.vm.sade.eperusteet.ylops.dto.tpo.export.TaiteenOpintokokonaisuusExportDto;
import fi.vm.sade.eperusteet.ylops.dto.tpo.export.TaiteenalaExportDto;
import fi.vm.sade.eperusteet.ylops.dto.tpo.export.TaiteenalanVaiheExportDto;
import fi.vm.sade.eperusteet.ylops.dto.tpo.export.TpoSisaltoExportDto;
import fi.vm.sade.eperusteet.ylops.repository.ops.OpetussuunnitelmaRepository;
import fi.vm.sade.eperusteet.ylops.repository.sisalto.SisaltoViiteRepository;
import fi.vm.sade.eperusteet.ylops.repository.teksti.TekstiKappaleRepository;
import fi.vm.sade.eperusteet.ylops.service.exception.BusinessRuleViolationException;
import fi.vm.sade.eperusteet.ylops.service.exception.NotExistsException;
import fi.vm.sade.eperusteet.ylops.service.external.EperusteetService;
import fi.vm.sade.eperusteet.ylops.service.external.KayttajanTietoService;
import fi.vm.sade.eperusteet.ylops.service.external.impl.perustedto.PerusteenLokalisoituTekstiDto;
import fi.vm.sade.eperusteet.ylops.service.external.impl.perustedto.PerusteenOsaDto;
import fi.vm.sade.eperusteet.ylops.service.mapping.DtoMapper;
import fi.vm.sade.eperusteet.ylops.service.ops.OpetussuunnitelmanMuokkaustietoService;
import fi.vm.sade.eperusteet.ylops.service.tpo.TaiteenperusopetusService;
import org.hibernate.Hibernate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static fi.vm.sade.eperusteet.ylops.service.util.Nulls.assertExists;

@Service
@Transactional
public class TaiteenperusopetusServiceImpl implements TaiteenperusopetusService {

    @Autowired
    private OpetussuunnitelmaRepository opetussuunnitelmaRepository;

    @Autowired
    private SisaltoViiteRepository sisaltoViiteRepository;

    @Autowired
    private TekstiKappaleRepository tekstiKappaleRepository;

    @Autowired
    private EperusteetService eperusteetService;

    @Autowired
    private KayttajanTietoService kayttajanTietoService;

    @Autowired
    private DtoMapper mapper;

    @Autowired
    private OpetussuunnitelmanMuokkaustietoService muokkaustietoService;

    @Override
    public List<TpoPerusteenTaiteenalaDto> getPerusteTaiteenalat(Long opsId) {
        return getPerusteTaiteenalat(getOps(opsId));
    }

    @Override
    public TpoPerusteenTaiteenalaDto getPerusteTaiteenala(Long opsId, Long perusteenTaiteenalaId) {
        return assertExists(findById(getPerusteTaiteenalat(opsId), perusteenTaiteenalaId),
                "Perusteen taiteenalaa ei löytynyt");
    }

    @Override
    public TpoPerusteenTaiteenalaVaiheDto getPerusteVaihe(Long opsId, Long perusteenVaiheId) {
        return assertExists(findPerusteVaihe(getPerusteTaiteenalat(opsId), perusteenVaiheId),
                "Perusteen vaihetta ei löytynyt");
    }

    @Override
    public SisaltoViiteKevytDto getRakenne(Long opsId) {
        Opetussuunnitelma ops = getOps(opsId);
        SisaltoViite root = sisaltoViiteRepository.findRoot(opsId);
        if (root == null) {
            return new SisaltoViiteKevytDto(null, SisaltoTyyppi.JUURI, null, null, false, false, new ArrayList<>());
        }
        return toKevyt(root, null, getPerusteTaiteenalat(ops));
    }

    @Override
    public List<TaiteenalaKevytDto> getTaiteenalat(Long opsId) {
        Opetussuunnitelma ops = getOps(opsId);
        SisaltoViite root = sisaltoViiteRepository.findRoot(opsId);
        if (root == null) {
            return new ArrayList<>();
        }
        List<TpoPerusteenTaiteenalaDto> perusteTaiteenalat = getPerusteTaiteenalat(ops);
        return lapset(root, SisaltoTyyppi.TAITEENALA)
                .map(taiteenala -> toTaiteenalaKevytDto(taiteenala, findById(perusteTaiteenalat, taiteenala.getPerusteenOsaId())))
                .collect(Collectors.toList());
    }

    @Override
    public List<TaiteenalaKevytDto> addTaiteenalat(Long opsId, List<Long> perusteenTaiteenalaIdt) {
        Opetussuunnitelma ops = getOps(opsId);
        List<TpoPerusteenTaiteenalaDto> perusteTaiteenalat = getPerusteTaiteenalat(ops);
        SisaltoViite root = getOrCreateRoot(ops);

        List<SisaltoViite> lisatyt = new ArrayList<>();
        for (Long perusteenTaiteenalaId : new LinkedHashSet<>(Optional.ofNullable(perusteenTaiteenalaIdt).orElse(Collections.emptyList()))) {
            TpoPerusteenTaiteenalaDto perusteTaiteenala = findById(perusteTaiteenalat, perusteenTaiteenalaId);
            if (perusteTaiteenala == null) {
                throw new NotExistsException("perusteen-taiteenalaa-ei-loytynyt");
            }
            if (findTaiteenala(root, perusteenTaiteenalaId) != null) {
                throw new BusinessRuleViolationException("taiteenala-on-jo-lisatty");
            }

            SisaltoViite taiteenala = new SisaltoViite(ops, SisaltoTyyppi.TAITEENALA);
            taiteenala.setPerusteenOsaId(perusteenTaiteenalaId);
            taiteenala.setTaiteenala(new Taiteenala());
            lisaaPuuttuvat(ops, taiteenala, perusteTaiteenala.getLapset(), new HashMap<>(), new ArrayList<>());
            root.addLapsi(taiteenala, taiteenalanSijainti(root, perusteenTaiteenalaId, perusteTaiteenalat));
            lisatyt.add(taiteenala);
        }

        sisaltoViiteRepository.flush();
        lisatyt.forEach(taiteenala -> addMuokkaustieto(opsId, taiteenala,
                nimi(findById(perusteTaiteenalat, taiteenala.getPerusteenOsaId())), MuokkausTapahtuma.LUONTI));
        return getTaiteenalat(opsId);
    }

    @Override
    public List<Long> kopioiTaiteenalat(Long opsId, Long pohjaId, List<Long> perusteenTaiteenalaIdt) {
        SisaltoViite pohjanRoot = sisaltoViiteRepository.findRoot(pohjaId);
        if (pohjanRoot == null || perusteenTaiteenalaIdt == null || perusteenTaiteenalaIdt.isEmpty()) {
            return new ArrayList<>();
        }

        Opetussuunnitelma ops = getOps(opsId);
        SisaltoViite root = getOrCreateRoot(ops);
        List<Long> kopioidut = new ArrayList<>();
        lapset(pohjanRoot, SisaltoTyyppi.TAITEENALA)
                .filter(taiteenala -> perusteenTaiteenalaIdt.contains(taiteenala.getPerusteenOsaId()))
                .filter(taiteenala -> findTaiteenala(root, taiteenala.getPerusteenOsaId()) == null)
                .forEach(taiteenala -> {
                    root.addLapsi(kopioi(ops, taiteenala));
                    kopioidut.add(taiteenala.getPerusteenOsaId());
                });
        sisaltoViiteRepository.flush();
        return kopioidut;
    }

    @Override
    public TaiteenalaDto getTaiteenala(Long opsId, Long taiteenalaId) {
        SisaltoViite taiteenala = requireSolmu(opsId, taiteenalaId, SisaltoTyyppi.TAITEENALA);
        List<TpoPerusteenTaiteenalaDto> perusteTaiteenalat = getPerusteTaiteenalat(taiteenala.getOwner());
        TpoPerusteenTaiteenalaDto perusteTaiteenala = findById(perusteTaiteenalat, taiteenala.getPerusteenOsaId());
        TaiteenalaDto dto = new TaiteenalaDto();
        dto.setId(taiteenala.getId());
        dto.setPerusteenTaiteenalaId(taiteenala.getPerusteenOsaId());
        dto.setPaikallinenTarkennus(mapper.map(taiteenala.getTaiteenala().getPaikallinenTarkennus(), LokalisoituTekstiDto.class));
        dto.setNimi(nimiDto(perusteTaiteenala));
        dto.setPerusteenTaiteenala(perusteTaiteenala);
        dto.setVaiheet(lapset(taiteenala, SisaltoTyyppi.TAITEENALAN_VAIHE)
                .map(vaihe -> toVaiheKevytDto(vaihe, perusteTaiteenala))
                .collect(Collectors.toList()));
        return dto;
    }

    @Override
    public TaiteenalaDto updateTaiteenala(Long opsId, Long taiteenalaId, TaiteenalaDto dto) {
        SisaltoViite taiteenala = requireSolmu(opsId, taiteenalaId, SisaltoTyyppi.TAITEENALA);
        taiteenala.getTaiteenala().setPaikallinenTarkennus(mapper.map(dto.getPaikallinenTarkennus(), LokalisoituTeksti.class));
        addMuokkaustieto(opsId, taiteenala, nimi(perusteTaiteenala(taiteenala)), MuokkausTapahtuma.PAIVITYS);
        return getTaiteenala(opsId, taiteenalaId);
    }

    @Override
    public void removeTaiteenala(Long opsId, Long taiteenalaId) {
        SisaltoViite taiteenala = requireSolmu(opsId, taiteenalaId, SisaltoTyyppi.TAITEENALA);
        addMuokkaustieto(opsId, taiteenala, nimi(perusteTaiteenala(taiteenala)), MuokkausTapahtuma.POISTO);
        poista(taiteenala);
    }

    @Override
    public TaiteenalanVaiheDto getVaihe(Long opsId, Long vaiheId) {
        SisaltoViite vaihe = requireSolmu(opsId, vaiheId, SisaltoTyyppi.TAITEENALAN_VAIHE);
        TpoPerusteenTaiteenalaVaiheDto perusteVaihe = perusteVaihe(vaihe);

        TaiteenalanVaiheDto dto = new TaiteenalanVaiheDto();
        dto.setId(vaihe.getId());
        dto.setPerusteenTaiteenalaVaiheId(vaihe.getPerusteenOsaId());
        dto.setPiilotettu(vaihe.isPiilotettu());
        dto.setNimi(nimiDto(perusteVaihe));
        dto.setPerusteenVaihe(perusteVaihe);
        dto.setVapaatTekstit(perusteenJarjestyksessa(
                mapper.mapAsList(vaihe.getVaihe().getVapaatTekstit(), VapaatekstiPaikallinentarkennusDto.class), perusteVaihe));
        dto.setOpintokokonaisuudet(lapset(vaihe, SisaltoTyyppi.TAITEEN_OPINTOKOKONAISUUS)
                .map(this::toOpintokokonaisuusKevytDto)
                .collect(Collectors.toList()));
        return dto;
    }

    @Override
    public void removeVaihe(Long opsId, Long vaiheId) {
        SisaltoViite solmu = requireSolmu(opsId, vaiheId, SisaltoTyyppi.TAITEENALAN_VAIHE);
        TpoPerusteenTaiteenalaVaiheDto perusteVaihe = perusteVaihe(solmu);
        if (perusteVaihe != null) {
            throw new BusinessRuleViolationException("perusteen-vaihetta-ei-voi-poistaa");
        }
        addMuokkaustieto(opsId, solmu, solmu.getNimi(), MuokkausTapahtuma.POISTO);
        poista(solmu);
    }

    @Override
    public TaiteenalanVaiheDto updateVaihe(Long opsId, Long vaiheId, TaiteenalanVaiheDto dto) {
        SisaltoViite solmu = requireSolmu(opsId, vaiheId, SisaltoTyyppi.TAITEENALAN_VAIHE);
        TaiteenalanVaihe vaihe = solmu.getVaihe();
        TpoPerusteenTaiteenalaVaiheDto perusteVaihe = perusteVaihe(solmu);
        Set<Long> perusteVapaatTekstit = perusteVaihe != null
                ? perusteVaihe.getVapaatTekstit().stream().map(PerusteKevytTekstiKappaleDto::getId).collect(Collectors.toSet())
                : Collections.emptySet();

        for (VapaatekstiPaikallinentarkennusDto vtDto : Optional.ofNullable(dto.getVapaatTekstit()).orElse(Collections.emptyList())) {
            if (vtDto.getPerusteenVapaaTekstiId() == null) {
                continue;
            }
            VapaatekstiPaikallinentarkennus vt = vaihe.getVapaatTekstit().stream()
                    .filter(v -> Objects.equals(v.getPerusteenVapaaTekstiId(), vtDto.getPerusteenVapaaTekstiId()))
                    .findFirst()
                    .orElse(null);
            if (vt == null) {
                if (!perusteVapaatTekstit.contains(vtDto.getPerusteenVapaaTekstiId())) {
                    continue;
                }
                vt = new VapaatekstiPaikallinentarkennus();
                vt.setPerusteenVapaaTekstiId(vtDto.getPerusteenVapaaTekstiId());
                vaihe.getVapaatTekstit().add(vt);
            }
            vt.setPaikallinenTarkennus(mapper.map(vtDto.getPaikallinenTarkennus(), LokalisoituTeksti.class));
        }
        solmu.setPiilotettu(dto.isPiilotettu());

        addMuokkaustieto(opsId, solmu, nimi(perusteVaihe), MuokkausTapahtuma.PAIVITYS);
        return getVaihe(opsId, vaiheId);
    }

    @Override
    public TaiteenOpintokokonaisuusDto addOpintokokonaisuus(Long opsId, Long vaiheId, TaiteenOpintokokonaisuusDto dto) {
        SisaltoViite vaihe = requireSolmu(opsId, vaiheId, SisaltoTyyppi.TAITEENALAN_VAIHE);
        TaiteenOpintokokonaisuus opintokokonaisuus = new TaiteenOpintokokonaisuus();
        applyOpintokokonaisuus(opintokokonaisuus, dto, perusteVaihe(vaihe));

        SisaltoViite solmu = new SisaltoViite(vaihe.getOwner(), SisaltoTyyppi.TAITEEN_OPINTOKOKONAISUUS);
        solmu.setOpintokokonaisuus(opintokokonaisuus);
        vaihe.addLapsi(solmu);
        sisaltoViiteRepository.flush();

        addMuokkaustieto(opsId, solmu, solmu.getNimi(), MuokkausTapahtuma.LUONTI);
        return toDto(solmu);
    }

    @Override
    public TaiteenOpintokokonaisuusDto getOpintokokonaisuus(Long opsId, Long opintokokonaisuusId) {
        return toDto(requireSolmu(opsId, opintokokonaisuusId, SisaltoTyyppi.TAITEEN_OPINTOKOKONAISUUS));
    }

    @Override
    public TaiteenOpintokokonaisuusDto updateOpintokokonaisuus(Long opsId, Long opintokokonaisuusId, TaiteenOpintokokonaisuusDto dto) {
        SisaltoViite solmu = requireSolmu(opsId, opintokokonaisuusId, SisaltoTyyppi.TAITEEN_OPINTOKOKONAISUUS);
        applyOpintokokonaisuus(solmu.getOpintokokonaisuus(), dto, perusteVaihe(solmu.getVanhempi()));
        sisaltoViiteRepository.flush();
        addMuokkaustieto(opsId, solmu, solmu.getNimi(), MuokkausTapahtuma.PAIVITYS);
        return toDto(solmu);
    }

    @Override
    public void removeOpintokokonaisuus(Long opsId, Long opintokokonaisuusId) {
        SisaltoViite solmu = requireSolmu(opsId, opintokokonaisuusId, SisaltoTyyppi.TAITEEN_OPINTOKOKONAISUUS);
        addMuokkaustieto(opsId, solmu, solmu.getNimi(), MuokkausTapahtuma.POISTO);
        poista(solmu);
    }

    @Override
    public TpoTekstikappaleDto addTekstikappale(Long opsId, Long taiteenalaId, Long vanhempiId, TpoTekstikappaleDto dto) {
        SisaltoViite taiteenala = requireSolmu(opsId, taiteenalaId, SisaltoTyyppi.TAITEENALA);
        SisaltoViite vanhempi = taiteenala;
        if (vanhempiId != null && !Objects.equals(vanhempiId, taiteenalaId)) {
            vanhempi = requireSolmu(opsId, vanhempiId, SisaltoTyyppi.TEKSTIKAPPALE);
            if (vanhempi.getYlin(SisaltoTyyppi.TAITEENALA) != taiteenala) {
                throw new NotExistsException("sisaltoa-ei-loytynyt");
            }
        }
        sisaltoViiteRepository.lock(taiteenala.getRoot());

        TekstiKappale tekstiKappale = new TekstiKappale();
        if (dto != null && dto.getTekstiKappale() != null) {
            tekstiKappale.setNimi(mapper.map(dto.getTekstiKappale().getNimi(), LokalisoituTeksti.class));
            tekstiKappale.setTeksti(mapper.map(dto.getTekstiKappale().getTeksti(), LokalisoituTeksti.class));
        }
        tekstiKappale.setTila(Tila.LUONNOS);
        tekstiKappale.setValmis(false);

        SisaltoViite solmu = new SisaltoViite(taiteenala.getOwner(), SisaltoTyyppi.TEKSTIKAPPALE);
        solmu.setTekstiKappale(tekstiKappaleRepository.save(tekstiKappale));
        vanhempi.addLapsi(solmu);
        sisaltoViiteRepository.flush();

        addMuokkaustieto(opsId, solmu, solmu.getNimi(), MuokkausTapahtuma.LUONTI);
        return getTekstikappale(opsId, solmu.getId());
    }

    @Override
    public TpoTekstikappaleDto getTekstikappale(Long opsId, Long tekstikappaleId) {
        SisaltoViite solmu = requireSolmu(opsId, tekstikappaleId, SisaltoTyyppi.TEKSTIKAPPALE);
        TekstiKappaleDto perusteenTekstikappale = perusteenTekstikappale(solmu);

        TpoTekstikappaleDto dto = new TpoTekstikappaleDto();
        dto.setId(solmu.getId());
        dto.setPiilotettu(solmu.isPiilotettu());
        dto.setNaytaPerusteenTeksti(solmu.isNaytaPerusteenTeksti());
        dto.setPerusteenOsaId(solmu.getPerusteenOsaId());
        dto.setTaiteenalaId(Optional.ofNullable(solmu.getYlin(SisaltoTyyppi.TAITEENALA)).map(SisaltoViite::getId).orElse(null));
        dto.setTekstiKappale(mapper.map(solmu.getTekstiKappale(), TekstiKappaleDto.class));
        dto.getTekstiKappale().setMuokkaaja(kayttajanTietoService.haeKayttajanimi(dto.getTekstiKappale().getMuokkaaja()));
        dto.setPerusteenTekstikappale(perusteenTekstikappale);
        dto.setPerusteestaPoistettu(solmu.getPerusteenOsaId() != null && perusteenTekstikappale == null);
        dto.setAlkuperaiset(alkuperaiset(solmu));
        return dto;
    }

    @Override
    public TpoTekstikappaleDto updateTekstikappale(Long opsId, Long tekstikappaleId, TpoTekstikappaleDto dto) {
        SisaltoViite solmu = requireSolmu(opsId, tekstikappaleId, SisaltoTyyppi.TEKSTIKAPPALE);
        sisaltoViiteRepository.lock(solmu.getRoot());

        TekstiKappale tekstiKappale = solmu.getTekstiKappale();
        tekstiKappaleRepository.lock(tekstiKappale);
        if (dto.getTekstiKappale() != null) {
            tekstiKappale.setTeksti(mapper.map(dto.getTekstiKappale().getTeksti(), LokalisoituTeksti.class));
            if (solmu.getPerusteenOsaId() == null && dto.getTekstiKappale().getNimi() != null) {
                tekstiKappale.setNimi(mapper.map(dto.getTekstiKappale().getNimi(), LokalisoituTeksti.class));
            }
            tekstiKappale.updateMuokkaustiedot();
            tekstiKappaleRepository.save(tekstiKappale);
        }
        solmu.setPiilotettu(dto.isPiilotettu());
        solmu.setNaytaPerusteenTeksti(dto.isNaytaPerusteenTeksti());
        sisaltoViiteRepository.flush();

        addMuokkaustieto(opsId, solmu, solmu.getNimi(), MuokkausTapahtuma.PAIVITYS);
        return getTekstikappale(opsId, tekstikappaleId);
    }

    @Override
    public void removeTekstikappale(Long opsId, Long tekstikappaleId) {
        SisaltoViite solmu = requireSolmu(opsId, tekstikappaleId, SisaltoTyyppi.TEKSTIKAPPALE);
        if (perusteenTekstikappale(solmu) != null) {
            throw new BusinessRuleViolationException("pakollista-tekstikappaletta-ei-voi-poistaa");
        }
        addMuokkaustieto(opsId, solmu, solmu.getNimi(), MuokkausTapahtuma.POISTO);
        poista(solmu);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RevisionKayttajaDto> getTekstikappaleVersiot(Long opsId, Long tekstikappaleId) {
        SisaltoViite solmu = requireSolmu(opsId, tekstikappaleId, SisaltoTyyppi.TEKSTIKAPPALE);
        List<RevisionKayttajaDto> revisions = mapper.mapAsList(
                tekstiKappaleRepository.getRevisions(solmu.getTekstiKappale().getId()), RevisionKayttajaDto.class);

        Map<String, KayttajanTietoDto> kayttajanTiedot = kayttajanTietoService.haeKayttajatiedot(revisions.stream()
                        .map(RevisionKayttajaDto::getMuokkaajaOid)
                        .collect(Collectors.toList())).stream()
                .collect(Collectors.toMap(KayttajanTietoDto::getOidHenkilo, kayttajanTieto -> kayttajanTieto, (a, b) -> a));
        revisions.forEach(revision -> revision.setKayttajanTieto(kayttajanTiedot.get(revision.getMuokkaajaOid())));
        return revisions;
    }

    @Override
    @Transactional(readOnly = true)
    public TekstiKappaleDto getTekstikappaleVersio(Long opsId, Long tekstikappaleId, Integer versio) {
        SisaltoViite solmu = requireSolmu(opsId, tekstikappaleId, SisaltoTyyppi.TEKSTIKAPPALE);
        TekstiKappale revisio = assertExists(tekstiKappaleRepository.findRevision(solmu.getTekstiKappale().getId(), versio),
                "Versiota ei löytynyt");
        TekstiKappaleDto dto = mapper.map(revisio, TekstiKappaleDto.class);
        dto.setMuokkaaja(kayttajanTietoService.haeKayttajanimi(dto.getMuokkaaja()));
        return dto;
    }

    @Override
    public TpoTekstikappaleDto palautaTekstikappaleVersio(Long opsId, Long tekstikappaleId, Integer versio) {
        SisaltoViite solmu = requireSolmu(opsId, tekstikappaleId, SisaltoTyyppi.TEKSTIKAPPALE);
        TekstiKappale tekstiKappale = solmu.getTekstiKappale();
        TekstiKappale revisio = assertExists(tekstiKappaleRepository.findRevision(tekstiKappale.getId(), versio),
                "Versiota ei löytynyt");
        tekstiKappaleRepository.lock(tekstiKappale);
        tekstiKappale.setTeksti(revisio.getTeksti());
        tekstiKappale.updateMuokkaustiedot();
        tekstiKappaleRepository.save(tekstiKappale);
        addMuokkaustieto(opsId, solmu, solmu.getNimi(), MuokkausTapahtuma.PALAUTUS);
        return getTekstikappale(opsId, tekstikappaleId);
    }

    @Override
    public TpoSisaltoExportDto getExportSisalto(Long opsId) {
        Opetussuunnitelma ops = getOps(opsId);
        TpoSisaltoExportDto dto = new TpoSisaltoExportDto();
        SisaltoViite root = sisaltoViiteRepository.findRoot(opsId);
        if (root == null) {
            return dto;
        }
        dto.setSisalto(toExportDto(root, getPerusteTaiteenalat(ops)));
        return dto;
    }

    private SisaltoViiteExportDto toExportDto(SisaltoViite solmu, List<TpoPerusteenTaiteenalaDto> perusteTaiteenalat) {
        SisaltoViiteExportDto dto = new SisaltoViiteExportDto();
        dto.setId(solmu.getId());
        dto.setTyyppi(solmu.getTyyppi());
        dto.setPerusteenOsaId(solmu.getPerusteenOsaId());
        dto.setPiilotettu(solmu.isPiilotettu());
        dto.setNaytaPerusteenTeksti(solmu.isNaytaPerusteenTeksti());

        switch (solmu.getTyyppi()) {
            case TAITEENALA -> {
                TpoPerusteenTaiteenalaDto perusteTaiteenala = findById(perusteTaiteenalat, solmu.getPerusteenOsaId());
                TaiteenalaExportDto taiteenala = new TaiteenalaExportDto();
                taiteenala.setId(solmu.getId());
                taiteenala.setPerusteenTaiteenalaId(solmu.getPerusteenOsaId());
                taiteenala.setNimi(nimiDto(perusteTaiteenala));
                taiteenala.setPaikallinenTarkennus(mapper.map(solmu.getTaiteenala().getPaikallinenTarkennus(), LokalisoituTekstiDto.class));
                taiteenala.setPerusteenTaiteenala(perusteTaiteenala);
                dto.setTaiteenala(taiteenala);
            }
            case TAITEENALAN_VAIHE -> {
                TpoPerusteenTaiteenalaVaiheDto perusteVaihe = findPerusteVaihe(perusteTaiteenalat, solmu.getPerusteenOsaId());
                TaiteenalanVaiheExportDto vaihe = new TaiteenalanVaiheExportDto();
                vaihe.setId(solmu.getId());
                vaihe.setPerusteenTaiteenalaVaiheId(solmu.getPerusteenOsaId());
                vaihe.setNimi(nimiDto(perusteVaihe));
                vaihe.setPerusteenVaihe(perusteVaihe);
                vaihe.setVapaatTekstit(perusteenJarjestyksessa(
                        mapper.mapAsList(solmu.getVaihe().getVapaatTekstit(), VapaatekstiPaikallinentarkennusDto.class), perusteVaihe));
                dto.setVaihe(vaihe);
            }
            case TAITEEN_OPINTOKOKONAISUUS -> {
                TaiteenOpintokokonaisuusExportDto opintokokonaisuus = mapper.map(solmu.getOpintokokonaisuus(), TaiteenOpintokokonaisuusExportDto.class);
                opintokokonaisuus.setId(solmu.getId());
                TpoPerusteenTaiteenalaVaiheDto perusteVaihe = findPerusteVaihe(perusteTaiteenalat, solmu.getVanhempi().getPerusteenOsaId());
                opintokokonaisuus.setTavoitealueet(valitutTavoitealueet(
                        perusteVaihe != null ? perusteVaihe.getTavoitealueet() : null, opintokokonaisuus.getTavoitealueValinnat()));
                dto.setOpintokokonaisuus(opintokokonaisuus);
            }
            case TEKSTIKAPPALE -> {
                dto.setTekstiKappale(mapper.map(solmu.getTekstiKappale(), TekstiKappaleDto.class));
                dto.setPerusteenTekstikappale(perusteenTekstikappale(solmu, perusteTaiteenalat));
                dto.setAlkuperaiset(alkuperaiset(solmu));
            }
            default -> {
            }
        }

        dto.setLapset(solmu.getLapset().stream()
                .filter(lapsi -> !lapsi.isPiilotettu())
                .map(lapsi -> toExportDto(lapsi, perusteTaiteenalat))
                .collect(Collectors.toList()));
        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean onkoPuuttuviaSisaltoja(Long opsId) {
        Opetussuunnitelma ops = getOps(opsId);
        SisaltoViite root = sisaltoViiteRepository.findRoot(opsId);
        if (root == null) {
            return false;
        }
        List<TpoPerusteenTaiteenalaDto> perusteTaiteenalat = getPerusteTaiteenalat(ops);
        return lapset(root, SisaltoTyyppi.TAITEENALA).anyMatch(taiteenala -> {
            TpoPerusteenTaiteenalaDto perusteTaiteenala = findById(perusteTaiteenalat, taiteenala.getPerusteenOsaId());
            if (perusteTaiteenala == null) {
                return false;
            }
            Set<Long> olemassaolevat = olemassaolevat(taiteenala).keySet();
            return synkronoitavat(perusteTaiteenala.getLapset())
                    .anyMatch(osa -> !olemassaolevat.contains(osa.getId()));
        });
    }

    @Override
    public void lisaaPuuttuvatSisallot(Long opsId) {
        Opetussuunnitelma ops = getOps(opsId);
        SisaltoViite root = sisaltoViiteRepository.findRoot(opsId);
        if (root == null) {
            return;
        }
        sisaltoViiteRepository.lock(root);
        List<TpoPerusteenTaiteenalaDto> perusteTaiteenalat = getPerusteTaiteenalat(ops);
        List<Map.Entry<SisaltoViite, LokalisoituTeksti>> lisatyt = new ArrayList<>();
        for (SisaltoViite taiteenala : lapset(root, SisaltoTyyppi.TAITEENALA).collect(Collectors.toList())) {
            TpoPerusteenTaiteenalaDto perusteTaiteenala = findById(perusteTaiteenalat, taiteenala.getPerusteenOsaId());
            if (perusteTaiteenala != null) {
                lisaaPuuttuvat(ops, taiteenala, perusteTaiteenala.getLapset(), olemassaolevat(taiteenala), lisatyt);
            }
        }
        if (lisatyt.isEmpty()) {
            return;
        }
        sisaltoViiteRepository.flush();
        lisatyt.forEach(lisatty -> addMuokkaustieto(opsId, lisatty.getKey(), lisatty.getValue(), MuokkausTapahtuma.LUONTI));
    }

    private Map<Long, SisaltoViite> olemassaolevat(SisaltoViite taiteenala) {
        return taiteenala.alipuu()
                .filter(solmu -> solmu != taiteenala && solmu.getPerusteenOsaId() != null)
                .collect(Collectors.toMap(SisaltoViite::getPerusteenOsaId, solmu -> solmu, (a, b) -> a, HashMap::new));
    }

    private Stream<PerusteenOsaDto.Laaja> synkronoitavat(List<TpoSisaltoViiteDto> perusteenLapset) {
        return Optional.ofNullable(perusteenLapset).orElse(Collections.emptyList()).stream()
                .filter(lapsi -> lapsi.getPerusteenOsa() != null && tyyppi(lapsi.getPerusteenOsa()) != null)
                .flatMap(lapsi -> tyyppi(lapsi.getPerusteenOsa()) == SisaltoTyyppi.TEKSTIKAPPALE
                        ? Stream.concat(Stream.of(lapsi.getPerusteenOsa()), synkronoitavat(lapsi.getLapset()))
                        : Stream.of(lapsi.getPerusteenOsa()));
    }

    private void lisaaPuuttuvat(Opetussuunnitelma ops,
                                SisaltoViite vanhempi,
                                List<TpoSisaltoViiteDto> perusteenLapset,
                                Map<Long, SisaltoViite> olemassaolevat,
                                List<Map.Entry<SisaltoViite, LokalisoituTeksti>> lisatyt) {
        int sijainti = 0;
        for (TpoSisaltoViiteDto perusteenLapsi : Optional.ofNullable(perusteenLapset).orElse(Collections.emptyList())) {
            PerusteenOsaDto.Laaja osa = perusteenLapsi.getPerusteenOsa();
            SisaltoTyyppi tyyppi = tyyppi(osa);
            if (tyyppi == null) {
                continue;
            }

            SisaltoViite solmu = olemassaolevat.get(osa.getId());
            if (solmu == null) {
                solmu = uusiSolmu(ops, tyyppi, osa);
                vanhempi.addLapsi(solmu, sijainti);
                olemassaolevat.put(osa.getId(), solmu);
                lisatyt.add(new AbstractMap.SimpleImmutableEntry<>(solmu, nimi(osa)));
            }
            if (solmu.getVanhempi() == vanhempi) {
                sijainti = vanhempi.getLapset().indexOf(solmu) + 1;
            }
            if (tyyppi == SisaltoTyyppi.TEKSTIKAPPALE) {
                lisaaPuuttuvat(ops, solmu, perusteenLapsi.getLapset(), olemassaolevat, lisatyt);
            }
        }
    }

    private SisaltoTyyppi tyyppi(PerusteenOsaDto.Laaja osa) {
        if (osa instanceof fi.vm.sade.eperusteet.ylops.service.external.impl.perustedto.TekstiKappaleDto) {
            return SisaltoTyyppi.TEKSTIKAPPALE;
        }
        if (osa instanceof TpoPerusteenTaiteenalaVaiheDto) {
            return SisaltoTyyppi.TAITEENALAN_VAIHE;
        }
        return null;
    }

    private SisaltoViite uusiSolmu(Opetussuunnitelma ops, SisaltoTyyppi tyyppi, PerusteenOsaDto.Laaja osa) {
        SisaltoViite solmu = new SisaltoViite(ops, tyyppi);
        solmu.setPerusteenOsaId(osa.getId());
        solmu.setPakollinen(true);

        if (tyyppi == SisaltoTyyppi.TEKSTIKAPPALE) {
            TekstiKappale tekstiKappale = new TekstiKappale();
            tekstiKappale.setNimi(mapper.map(osa, TekstiKappale.class).getNimi());
            tekstiKappale.setTila(Tila.LUONNOS);
            tekstiKappale.setValmis(false);
            solmu.setTekstiKappale(tekstiKappaleRepository.save(tekstiKappale));
        } else if (tyyppi == SisaltoTyyppi.TAITEENALAN_VAIHE) {
            TaiteenalanVaihe vaihe = new TaiteenalanVaihe();
            ((TpoPerusteenTaiteenalaVaiheDto) osa).getVapaatTekstit().stream()
                    .filter(vt -> vt.getId() != null)
                    .forEach(vt -> {
                        VapaatekstiPaikallinentarkennus tarkennus = new VapaatekstiPaikallinentarkennus();
                        tarkennus.setPerusteenVapaaTekstiId(vt.getId());
                        vaihe.getVapaatTekstit().add(tarkennus);
                    });
            solmu.setVaihe(vaihe);
        }
        return solmu;
    }

    private int taiteenalanSijainti(SisaltoViite root, Long perusteenTaiteenalaId, List<TpoPerusteenTaiteenalaDto> perusteTaiteenalat) {
        List<Long> jarjestys = perusteTaiteenalat.stream().map(TpoPerusteenTaiteenalaDto::getId).collect(Collectors.toList());
        int indeksi = jarjestys.indexOf(perusteenTaiteenalaId);
        return (int) root.getLapset().stream()
                .filter(lapsi -> {
                    int lapsenIndeksi = jarjestys.indexOf(lapsi.getPerusteenOsaId());
                    return lapsenIndeksi >= 0 && lapsenIndeksi < indeksi;
                })
                .count();
    }

    private SisaltoViite kopioi(Opetussuunnitelma ops, SisaltoViite original) {
        SisaltoViite kopio = new SisaltoViite(ops, original.getTyyppi());
        kopio.setPerusteenOsaId(original.getPerusteenOsaId());
        kopio.setPakollinen(original.isPakollinen());
        kopio.setPiilotettu(original.isPiilotettu());
        kopio.setNaytaPerusteenTeksti(original.isNaytaPerusteenTeksti());
        if (original.getTaiteenala() != null) {
            kopio.setTaiteenala(Taiteenala.copy(original.getTaiteenala()));
        }
        if (original.getVaihe() != null) {
            kopio.setVaihe(TaiteenalanVaihe.copy(original.getVaihe()));
        }
        if (original.getOpintokokonaisuus() != null) {
            kopio.setOpintokokonaisuus(TaiteenOpintokokonaisuus.copy(original.getOpintokokonaisuus()));
        }
        if (original.getTekstiKappale() != null) {
            kopio.setTekstiKappale(tekstiKappaleRepository.save(original.getTekstiKappale().copy()));
        }
        original.getLapset().forEach(lapsi -> kopio.addLapsi(kopioi(ops, lapsi)));
        return kopio;
    }

    private SisaltoViiteKevytDto toKevyt(SisaltoViite solmu, Set<Long> perusteenOsaIdt, List<TpoPerusteenTaiteenalaDto> perusteTaiteenalat) {
        Set<Long> taiteenalanOsat = perusteenOsaIdt;
        LokalisoituTekstiDto nimi = null;
        boolean perusteestaPoistettu = false;

        switch (solmu.getTyyppi()) {
            case TAITEENALA -> {
                TpoPerusteenTaiteenalaDto perusteTaiteenala = findById(perusteTaiteenalat, solmu.getPerusteenOsaId());
                nimi = nimiDto(perusteTaiteenala);
                taiteenalanOsat = perusteenOsaIdt(perusteTaiteenala);
            }
            case TAITEENALAN_VAIHE -> {
                nimi = nimiDto(findPerusteVaihe(perusteTaiteenalat, solmu.getPerusteenOsaId()));
                perusteestaPoistettu = taiteenalanOsat != null && !taiteenalanOsat.contains(solmu.getPerusteenOsaId());
            }
            case TEKSTIKAPPALE -> {
                nimi = mapper.map(solmu.getNimi(), LokalisoituTekstiDto.class);
                perusteestaPoistettu = solmu.getPerusteenOsaId() != null
                        && taiteenalanOsat != null && !taiteenalanOsat.contains(solmu.getPerusteenOsaId());
            }
            case TAITEEN_OPINTOKOKONAISUUS -> nimi = mapper.map(solmu.getNimi(), LokalisoituTekstiDto.class);
            default -> {
            }
        }

        Set<Long> lastenOsat = taiteenalanOsat;
        return new SisaltoViiteKevytDto(
                solmu.getId(),
                solmu.getTyyppi(),
                solmu.getPerusteenOsaId(),
                nimi,
                solmu.isPiilotettu(),
                perusteestaPoistettu,
                solmu.getLapset().stream()
                        .map(lapsi -> toKevyt(lapsi, lastenOsat, perusteTaiteenalat))
                        .collect(Collectors.toList()));
    }

    private TaiteenalaKevytDto toTaiteenalaKevytDto(SisaltoViite taiteenala, TpoPerusteenTaiteenalaDto perusteTaiteenala) {
        TaiteenalaKevytDto dto = new TaiteenalaKevytDto();
        dto.setId(taiteenala.getId());
        dto.setPerusteenTaiteenalaId(taiteenala.getPerusteenOsaId());
        dto.setNimi(nimiDto(perusteTaiteenala));
        dto.setVaiheet(lapset(taiteenala, SisaltoTyyppi.TAITEENALAN_VAIHE)
                .map(vaihe -> toVaiheKevytDto(vaihe, perusteTaiteenala))
                .collect(Collectors.toList()));
        return dto;
    }

    private TaiteenalanVaiheKevytDto toVaiheKevytDto(SisaltoViite vaihe, TpoPerusteenTaiteenalaDto perusteTaiteenala) {
        TaiteenalanVaiheKevytDto dto = new TaiteenalanVaiheKevytDto();
        dto.setId(vaihe.getId());
        dto.setPerusteenTaiteenalaVaiheId(vaihe.getPerusteenOsaId());
        dto.setPiilotettu(vaihe.isPiilotettu());
        dto.setNimi(nimiDto(findById(perusteTaiteenala != null ? perusteTaiteenala.getVaiheet() : Collections.emptyList(),
                vaihe.getPerusteenOsaId())));
        dto.setOpintokokonaisuudet(lapset(vaihe, SisaltoTyyppi.TAITEEN_OPINTOKOKONAISUUS)
                .map(this::toOpintokokonaisuusKevytDto)
                .collect(Collectors.toList()));
        return dto;
    }

    private TaiteenOpintokokonaisuusKevytDto toOpintokokonaisuusKevytDto(SisaltoViite solmu) {
        TaiteenOpintokokonaisuusKevytDto dto = mapper.map(solmu.getOpintokokonaisuus(), TaiteenOpintokokonaisuusKevytDto.class);
        dto.setId(solmu.getId());
        return dto;
    }

    private TaiteenOpintokokonaisuusDto toDto(SisaltoViite solmu) {
        TaiteenOpintokokonaisuusDto dto = mapper.map(solmu.getOpintokokonaisuus(), TaiteenOpintokokonaisuusDto.class);
        dto.setId(solmu.getId());
        return dto;
    }

    private void applyOpintokokonaisuus(TaiteenOpintokokonaisuus opintokokonaisuus,
                                        TaiteenOpintokokonaisuusDto dto,
                                        TpoPerusteenTaiteenalaVaiheDto perusteVaihe) {
        List<TavoitealueValinta> valinnat = validoiTavoitealueValinnat(dto.getTavoitealueValinnat(),
                opintokokonaisuus.getTavoitealueValinnat(), perusteVaihe);

        dto.setId(opintokokonaisuus.getId());
        dto.setTavoitealueValinnat(null);
        mapper.map(dto, Hibernate.unproxy(opintokokonaisuus, TaiteenOpintokokonaisuus.class));
        opintokokonaisuus.setTavoitealueValinnat(valinnat);
    }

    private List<TavoitealueValinta> validoiTavoitealueValinnat(List<TavoitealueValintaDto> pyydetyt,
                                                                Collection<TavoitealueValinta> nykyiset,
                                                                TpoPerusteenTaiteenalaVaiheDto perusteVaihe) {
        Map<Long, PerusteTavoiteAlueDto> alueet = perusteVaihe == null
                ? Collections.emptyMap()
                : perusteVaihe.getTavoitealueet().stream()
                        .filter(alue -> alue.getId() != null)
                        .collect(Collectors.toMap(PerusteTavoiteAlueDto::getId, alue -> alue, (a, b) -> a));
        Set<String> tallennetut = nykyiset.stream()
                .map(valinta -> avain(valinta.getTavoitealueId(), valinta.getKoodiUri()))
                .collect(Collectors.toSet());

        Set<String> nakyneet = new LinkedHashSet<>();
        List<TavoitealueValinta> result = new ArrayList<>();
        for (TavoitealueValintaDto valinta : Optional.ofNullable(pyydetyt).orElse(Collections.emptyList())) {
            if (valinta == null || valinta.getTavoitealueId() == null || !StringUtils.hasText(valinta.getKoodiUri())) {
                continue;
            }
            if (!nakyneet.add(avain(valinta.getTavoitealueId(), valinta.getKoodiUri()))) {
                continue;
            }
            boolean tallennettu = tallennetut.contains(avain(valinta.getTavoitealueId(), valinta.getKoodiUri()));
            if (!tallennettu && !kuuluuAlueeseen(alueet.get(valinta.getTavoitealueId()), valinta.getKoodiUri())) {
                throw new BusinessRuleViolationException("tavoitealue-ei-kuulu-vaiheeseen");
            }
            result.add(new TavoitealueValinta(valinta.getTavoitealueId(), valinta.getKoodiUri()));
        }
        return result;
    }

    private boolean kuuluuAlueeseen(PerusteTavoiteAlueDto alue, String uri) {
        if (alue == null) {
            return false;
        }
        if (alue.getOtsikko() != null && uri.equals(alue.getOtsikko().getUri())) {
            return true;
        }
        return Optional.ofNullable(alue.getTavoitteet()).orElse(Collections.emptyList()).stream()
                .anyMatch(tavoite -> tavoite != null && uri.equals(tavoite.getUri()));
    }

    private String avain(Long tavoitealueId, String koodiUri) {
        return tavoitealueId + "\0" + koodiUri;
    }

    private List<PerusteTavoiteAlueDto> valitutTavoitealueet(List<PerusteTavoiteAlueDto> perusteAlueet,
                                                              List<TavoitealueValintaDto> valinnat) {
        if (perusteAlueet == null || valinnat == null) {
            return Collections.emptyList();
        }
        Map<Long, Set<String>> urit = valinnat.stream()
                .filter(valinta -> valinta.getTavoitealueId() != null && StringUtils.hasText(valinta.getKoodiUri()))
                .collect(Collectors.groupingBy(TavoitealueValintaDto::getTavoitealueId,
                        Collectors.mapping(TavoitealueValintaDto::getKoodiUri, Collectors.toSet())));
        return perusteAlueet.stream()
                .filter(alue -> urit.containsKey(alue.getId()))
                .map(alue -> new PerusteTavoiteAlueDto(
                        alue.getId(),
                        alue.getTavoiteAlueTyyppi(),
                        alue.getOtsikko(),
                        alue.getTavoitteidenJohdanto(),
                        Optional.ofNullable(alue.getTavoitteet()).orElse(Collections.emptyList()).stream()
                                .filter(tavoite -> tavoite != null && urit.get(alue.getId()).contains(tavoite.getUri()))
                                .collect(Collectors.toList()),
                        new ArrayList<>(Optional.ofNullable(alue.getKeskeisetSisaltoalueet()).orElse(Collections.emptyList()))))
                .collect(Collectors.toList());
    }

    private List<VapaatekstiPaikallinentarkennusDto> perusteenJarjestyksessa(List<VapaatekstiPaikallinentarkennusDto> tarkennukset,
                                                                              TpoPerusteenTaiteenalaVaiheDto perusteVaihe) {
        if (perusteVaihe == null) {
            return tarkennukset;
        }
        return perusteVaihe.getVapaatTekstit().stream()
                .filter(vt -> vt.getId() != null)
                .map(vt -> tarkennukset.stream()
                        .filter(v -> Objects.equals(v.getPerusteenVapaaTekstiId(), vt.getId()))
                        .findFirst()
                        .orElseGet(() -> new VapaatekstiPaikallinentarkennusDto(vt.getId(), null)))
                .collect(Collectors.toList());
    }

    private TekstiKappaleDto perusteenTekstikappale(SisaltoViite solmu) {
        return perusteenTekstikappale(solmu, getPerusteTaiteenalat(solmu.getOwner()));
    }

    private TekstiKappaleDto perusteenTekstikappale(SisaltoViite solmu, List<TpoPerusteenTaiteenalaDto> perusteTaiteenalat) {
        SisaltoViite taiteenala = solmu.getYlin(SisaltoTyyppi.TAITEENALA);
        TpoPerusteenTaiteenalaDto perusteTaiteenala = taiteenala != null
                ? findById(perusteTaiteenalat, taiteenala.getPerusteenOsaId())
                : null;
        if (perusteTaiteenala == null || solmu.getPerusteenOsaId() == null) {
            return null;
        }
        return perusteenAlipuu(perusteTaiteenala)
                .map(TpoSisaltoViiteDto::getPerusteenOsa)
                .filter(fi.vm.sade.eperusteet.ylops.service.external.impl.perustedto.TekstiKappaleDto.class::isInstance)
                .map(fi.vm.sade.eperusteet.ylops.service.external.impl.perustedto.TekstiKappaleDto.class::cast)
                .filter(osa -> Objects.equals(osa.getId(), solmu.getPerusteenOsaId()))
                .findFirst()
                .map(osa -> TekstiKappaleDto.builder()
                        .id(osa.getId())
                        .nimi(lokalisoitu(osa.getNimi()))
                        .teksti(lokalisoitu(osa.getTeksti()))
                        .build())
                .orElse(null);
    }

    private List<TekstiKappaleDto> alkuperaiset(SisaltoViite solmu) {
        List<TekstiKappaleDto> alkuperaiset = new ArrayList<>();
        SisaltoViite taiteenala = solmu.getYlin(SisaltoTyyppi.TAITEENALA);
        if (taiteenala == null || solmu.getPerusteenOsaId() == null) {
            return alkuperaiset;
        }
        Opetussuunnitelma pohja = solmu.getOwner().getPohja();
        while (pohja != null && alkuperaiset.size() < 2) {
            SisaltoViite pohjanRoot = sisaltoViiteRepository.findRoot(pohja.getId());
            if (pohjanRoot != null) {
                findTaiteenalaStream(pohjanRoot, taiteenala.getPerusteenOsaId())
                        .flatMap(SisaltoViite::alipuu)
                        .filter(pohjanSolmu -> pohjanSolmu.getTyyppi() == SisaltoTyyppi.TEKSTIKAPPALE
                                && Objects.equals(pohjanSolmu.getPerusteenOsaId(), solmu.getPerusteenOsaId())
                                && pohjanSolmu.getTekstiKappale() != null)
                        .findFirst()
                        .ifPresent(pohjanSolmu -> alkuperaiset.add(mapper.map(pohjanSolmu.getTekstiKappale(), TekstiKappaleDto.class)));
            }
            pohja = pohja.getPohja();
        }
        return alkuperaiset;
    }

    private Stream<TpoSisaltoViiteDto> perusteenAlipuu(TpoPerusteenTaiteenalaDto perusteTaiteenala) {
        return Optional.ofNullable(perusteTaiteenala.getLapset()).orElse(Collections.emptyList()).stream()
                .flatMap(this::alipuu);
    }

    private Stream<TpoSisaltoViiteDto> alipuu(TpoSisaltoViiteDto viite) {
        return Stream.concat(Stream.of(viite),
                Optional.ofNullable(viite.getLapset()).orElse(Collections.emptyList()).stream().flatMap(this::alipuu));
    }

    private Set<Long> perusteenOsaIdt(TpoPerusteenTaiteenalaDto perusteTaiteenala) {
        if (perusteTaiteenala == null) {
            return null;
        }
        return perusteenAlipuu(perusteTaiteenala)
                .map(TpoSisaltoViiteDto::getPerusteenOsa)
                .filter(Objects::nonNull)
                .map(PerusteenOsaDto::getId)
                .collect(Collectors.toSet());
    }

    private LokalisoituTekstiDto lokalisoitu(PerusteenLokalisoituTekstiDto teksti) {
        return teksti != null ? new LokalisoituTekstiDto(teksti.asMap()) : null;
    }

    private Stream<SisaltoViite> lapset(SisaltoViite solmu, SisaltoTyyppi tyyppi) {
        return solmu.getLapset().stream().filter(lapsi -> lapsi.getTyyppi() == tyyppi);
    }

    private SisaltoViite findTaiteenala(SisaltoViite root, Long perusteenTaiteenalaId) {
        return findTaiteenalaStream(root, perusteenTaiteenalaId).findFirst().orElse(null);
    }

    private Stream<SisaltoViite> findTaiteenalaStream(SisaltoViite root, Long perusteenTaiteenalaId) {
        return lapset(root, SisaltoTyyppi.TAITEENALA)
                .filter(taiteenala -> Objects.equals(taiteenala.getPerusteenOsaId(), perusteenTaiteenalaId));
    }

    private void poista(SisaltoViite solmu) {
        SisaltoViite vanhempi = solmu.getVanhempi();
        vanhempi.removeLapsi(solmu);
        sisaltoViiteRepository.flush();
    }

    private TpoPerusteenTaiteenalaDto perusteTaiteenala(SisaltoViite solmu) {
        SisaltoViite taiteenala = solmu.getYlin(SisaltoTyyppi.TAITEENALA);
        return taiteenala != null
                ? findById(getPerusteTaiteenalat(solmu.getOwner()), taiteenala.getPerusteenOsaId())
                : null;
    }

    private TpoPerusteenTaiteenalaVaiheDto perusteVaihe(SisaltoViite vaihe) {
        return vaihe != null
                ? findPerusteVaihe(getPerusteTaiteenalat(vaihe.getOwner()), vaihe.getPerusteenOsaId())
                : null;
    }

    private LokalisoituTekstiDto nimiDto(PerusteenOsaDto perusteenOsa) {
        return perusteenOsa != null ? mapper.map(perusteenOsa.getNimi(), LokalisoituTekstiDto.class) : null;
    }

    private LokalisoituTeksti nimi(PerusteenOsaDto perusteenOsa) {
        return perusteenOsa != null && perusteenOsa.getNimi() != null && perusteenOsa.getNimi().getTekstit() != null
                ? LokalisoituTeksti.of(perusteenOsa.getNimi().getTekstit())
                : null;
    }

    private void addMuokkaustieto(Long opsId, SisaltoViite solmu, LokalisoituTeksti nimi, MuokkausTapahtuma tapahtuma) {
        muokkaustietoService.addOpsMuokkausTieto(opsId,
                new HistoriaTapahtumaAuditointitiedoilla(solmu.getId(), nimi, solmu.getNavigationType()),
                tapahtuma);
    }

    private Opetussuunnitelma getOps(Long opsId) {
        return assertExists(opetussuunnitelmaRepository.findOne(opsId), "Pyydettyä opetussuunnitelmaa ei ole olemassa");
    }

    private SisaltoViite getOrCreateRoot(Opetussuunnitelma ops) {
        SisaltoViite root = sisaltoViiteRepository.findRoot(ops.getId());
        if (root == null) {
            root = sisaltoViiteRepository.save(new SisaltoViite(ops, SisaltoTyyppi.JUURI));
        }
        return root;
    }

    private SisaltoViite requireSolmu(Long opsId, Long id, SisaltoTyyppi tyyppi) {
        SisaltoViite solmu = sisaltoViiteRepository.findOneByOwnerIdAndId(opsId, id);
        if (solmu == null || solmu.getTyyppi() != tyyppi) {
            throw new NotExistsException("sisaltoa-ei-loytynyt");
        }
        return solmu;
    }

    private List<TpoPerusteenTaiteenalaDto> getPerusteTaiteenalat(Opetussuunnitelma ops) {
        PerusteDto peruste = eperusteetService.getPeruste(ops.getPerusteenDiaarinumero());
        TPOOpetuksenSisaltoDto tpo = peruste.getTpo();
        if (tpo == null) {
            throw new NotExistsException("tpo-perustetta-ei-loytynyt");
        }
        return tpo.getTaiteenalat();
    }

    private TpoPerusteenTaiteenalaVaiheDto findPerusteVaihe(List<TpoPerusteenTaiteenalaDto> taiteenalat, Long id) {
        return taiteenalat.stream()
                .flatMap(ta -> ta.getVaiheet().stream())
                .filter(v -> Objects.equals(v.getId(), id))
                .findFirst()
                .orElse(null);
    }

    private <T extends PerusteenOsaDto> T findById(List<T> lista, Long id) {
        return lista.stream()
                .filter(item -> Objects.equals(item.getId(), id))
                .findFirst()
                .orElse(null);
    }
}
