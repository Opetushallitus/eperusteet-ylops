package fi.vm.sade.eperusteet.ylops.service.lops2019.impl;

import fi.vm.sade.eperusteet.ylops.domain.KoulutustyyppiToteutus;
import fi.vm.sade.eperusteet.ylops.domain.MuokkausTapahtuma;
import fi.vm.sade.eperusteet.ylops.domain.lops2019.Lops2019Opintojakso;
import fi.vm.sade.eperusteet.ylops.domain.lops2019.Lops2019OpintojaksonModuuli;
import fi.vm.sade.eperusteet.ylops.domain.lops2019.Poistettu;
import fi.vm.sade.eperusteet.ylops.domain.lops2019.PoistetunTyyppi;
import fi.vm.sade.eperusteet.ylops.domain.ops.Opetussuunnitelma;
import fi.vm.sade.eperusteet.ylops.dto.KoodiDto;
import fi.vm.sade.eperusteet.ylops.dto.RevisionDto;
import fi.vm.sade.eperusteet.ylops.dto.koodisto.KoodistoKoodiDto;
import fi.vm.sade.eperusteet.ylops.dto.koodisto.KoodistoUriArvo;
import fi.vm.sade.eperusteet.ylops.dto.lops2019.Lops2019OpintojaksoBaseDto;
import fi.vm.sade.eperusteet.ylops.dto.lops2019.Lops2019OpintojaksoDto;
import fi.vm.sade.eperusteet.ylops.dto.lops2019.Lops2019OpintojaksoPerusteDto;
import fi.vm.sade.eperusteet.ylops.dto.lops2019.Lops2019OpintojaksonModuuliDto;
import fi.vm.sade.eperusteet.ylops.dto.lops2019.Lops2019OpintojaksonOppiaineDto;
import fi.vm.sade.eperusteet.ylops.dto.lops2019.Lops2019PaikallinenOppiaineDto;
import fi.vm.sade.eperusteet.ylops.dto.ops.OpetussuunnitelmaDto;
import fi.vm.sade.eperusteet.ylops.dto.peruste.lops2019.Lops2019SisaltoDto;
import fi.vm.sade.eperusteet.ylops.dto.peruste.lops2019.oppiaineet.Lops2019OppiaineKaikkiDto;
import fi.vm.sade.eperusteet.ylops.dto.peruste.lops2019.oppiaineet.moduuli.Lops2019ModuuliBaseDto;
import fi.vm.sade.eperusteet.ylops.repository.lops2019.Lops2019OpintojaksoRepository;
import fi.vm.sade.eperusteet.ylops.repository.lops2019.Lops2019OppiaineRepository;
import fi.vm.sade.eperusteet.ylops.repository.lops2019.Lops2019SisaltoRepository;
import fi.vm.sade.eperusteet.ylops.repository.lops2019.PoistetutRepository;
import fi.vm.sade.eperusteet.ylops.repository.ops.OpetussuunnitelmaRepository;
import fi.vm.sade.eperusteet.ylops.service.exception.BusinessRuleViolationException;
import fi.vm.sade.eperusteet.ylops.service.external.KayttajanTietoService;
import fi.vm.sade.eperusteet.ylops.service.external.KoodistoService;
import fi.vm.sade.eperusteet.ylops.service.lops2019.Lops2019OpintojaksoService;
import fi.vm.sade.eperusteet.ylops.service.lops2019.Lops2019OppiaineService;
import fi.vm.sade.eperusteet.ylops.service.lops2019.Lops2019Service;
import fi.vm.sade.eperusteet.ylops.service.mapping.DtoMapper;
import fi.vm.sade.eperusteet.ylops.service.ops.OpetussuunnitelmaService;
import fi.vm.sade.eperusteet.ylops.service.ops.OpetussuunnitelmanMuokkaustietoService;
import fi.vm.sade.eperusteet.ylops.service.ops.PoistoService;
import fi.vm.sade.eperusteet.ylops.service.ops.ValidointiService;
import fi.vm.sade.eperusteet.ylops.service.util.UpdateWrapperDto;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;

import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@Transactional
public class Lops2019OpintojaksoServiceImpl implements Lops2019OpintojaksoService {

    private static final Logger LOG = LoggerFactory.getLogger(Lops2019OpintojaksoServiceImpl.class);

    @Autowired
    private Lops2019OppiaineRepository oppiaineRepository;

    @Autowired
    private PoistoService poistoService;

    @Autowired
    private Lops2019OpintojaksoRepository opintojaksoRepository;

    @Autowired
    private Lops2019SisaltoRepository sisaltoRepository;

    @Autowired
    private OpetussuunnitelmaService opetussuunnitelmaService;

    @Autowired
    private OpetussuunnitelmaRepository opetussuunnitelmaRepository;

    @Autowired
    private Lops2019Service lopsService;

    @Autowired
    private KayttajanTietoService kayttajanTietoService;

    @Autowired
    private KoodistoService koodistoService;

    @Autowired
    private PoistetutRepository poistetutRepository;

    @Autowired
    private DtoMapper mapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private OpetussuunnitelmanMuokkaustietoService muokkaustietoService;

    @Autowired
    private Lops2019OppiaineService lops2019OppiaineService;

    @Autowired
    private ValidointiService validointiService;

    private Opetussuunnitelma getOpetussuunnitelma(Long opsId) {
        Opetussuunnitelma ops = opetussuunnitelmaRepository.findOne(opsId);
        if (ops == null) {
            throw new BusinessRuleViolationException("opetussuunnitelmaa-ei-loytynyt");
        }
        else if (!KoulutustyyppiToteutus.LOPS2019.equals(ops.getToteutus())) {
            throw new BusinessRuleViolationException("opetussuunnitelma-vaaran-tyyppinen");
        }
        else {
            return ops;
        }
    }

    @Override
    public long getOpintojaksonLaajuus(Long opsId, Lops2019OpintojaksoDto opintojakso) {

        Long laajuudet = 0l;

        if (!CollectionUtils.isEmpty(opintojakso.getPaikallisetOpintojaksot())) {
            laajuudet += opintojakso.getPaikallisetOpintojaksot().stream()
                    .map(paikallinenOpintojakso -> getOpintojaksonLaajuus(opsId, paikallinenOpintojakso))
                    .mapToLong(Long::longValue)
                    .sum();
        }

        laajuudet +=  opintojakso.getOppiaineet().stream()
            .filter(Objects::nonNull)
            .map(Lops2019OpintojaksonOppiaineDto::getLaajuus)
            .filter(Objects::nonNull)
            .mapToLong(Long::longValue)
            .sum();

        Set<String> moduulikoodit = opintojakso.getModuulit().stream()
                .map(Lops2019OpintojaksonModuuliDto::getKoodiUri)
                .collect(Collectors.toSet());
        Set<fi.vm.sade.eperusteet.ylops.dto.peruste.lops2019.oppiaineet.moduuli.Lops2019ModuuliDto> perusteModuulit
                = lopsService.getPerusteModuulitImpl(opsId, moduulikoodit);
        laajuudet +=  perusteModuulit.stream()
                .map(fi.vm.sade.eperusteet.ylops.dto.peruste.lops2019.oppiaineet.moduuli.Lops2019ModuuliDto::getLaajuus)
                .mapToLong(BigDecimal::longValue)
                .sum();

        return laajuudet;
    }

    private Lops2019Opintojakso getOpintojakso(Long opsId, Long opintojaksoId) {
        Opetussuunnitelma ops = getOpetussuunnitelma(opsId);
        Lops2019Opintojakso opintojakso = ops.getLops2019().getOpintojakso(opintojaksoId);
        if (opintojakso == null) {
            throw new BusinessRuleViolationException("opintojaksoa-ei-ole");
        }
        return opintojakso;
    }

    @Override
    public <T extends Lops2019OpintojaksoBaseDto> List<T> getAll(Long opsId, Class<T> clz) {
        Opetussuunnitelma opetussuunnitelma = getOpetussuunnitelma(opsId);
        return mapLaajuudet(opetussuunnitelma.getLops2019().getOpintojaksot(), opsId, clz);
    }

    @Override
    public List<Lops2019OpintojaksoDto> getAll(Long opsId) {
        return getAll(opsId, Lops2019OpintojaksoDto.class);
    }

    @Override
    public List<Lops2019OpintojaksoDto> getTuodut(Long opsId) {
        return getTuodut(opsId, Lops2019OpintojaksoDto.class);
    }

    @Override
    public <T extends Lops2019OpintojaksoBaseDto> List<T> getTuodut(Long opsId, Class<T> clz) {
        Opetussuunnitelma ops = getOpetussuunnitelma(opsId);
        Set<Lops2019Opintojakso> opintojaksot = new HashSet<>();
        Set<Long> poistetut = poistetutRepository.findAllByOpetussuunnitelmaAndTyyppi(ops, PoistetunTyyppi.TUOTU_OPINTOJAKSO).stream()
                .map(Poistettu::getPoistettuId)
                .collect(Collectors.toSet());

        while (ops.getPohja() != null && ops.isTuoPohjanOpintojaksot()) {
            Set<Lops2019Opintojakso> pohjanOpintojaksot = ops.getPohja().getLops2019().getOpintojaksot().stream()
                    .filter(oj -> !poistetut.contains(oj.getId()))
                    .collect(Collectors.toSet());
            opintojaksot.addAll(pohjanOpintojaksot);
            ops = ops.getPohja();
        }
        List<T> result = mapLaajuudet(opintojaksot, opsId, clz);
        result.forEach(oj -> oj.setTuotu(true));
        return result;
    }

    @Override
    public <T extends Lops2019OpintojaksoBaseDto> List<T> getAllTuodut(Long opsId, Class<T> clz) {
        List<T> opintojaksot = getAll(opsId, clz);
        opintojaksot.addAll(getTuodut(opsId, clz));
        return opintojaksot;
    }

    private <T extends Lops2019OpintojaksoBaseDto> List<T> mapLaajuudet(Set<Lops2019Opintojakso> opintojaksot, Long opsId, Class<T> clz) {
        return opintojaksot.stream()
                .map(oj -> mapper.map(oj, clz))
                .map(oj -> {
                    if (Lops2019OpintojaksoDto.class.isAssignableFrom(clz)) {
                        Lops2019OpintojaksoDto full = (Lops2019OpintojaksoDto) oj;
                        full.setLaajuus(getOpintojaksonLaajuus(opsId, full));
                        if (full.getPaikallisetOpintojaksot() != null) {
                            full.getPaikallisetOpintojaksot().forEach(paikallinenOpintojakso -> {
                                paikallinenOpintojakso.setLaajuus(getOpintojaksonLaajuus(opsId, paikallinenOpintojakso));
                            });
                        }
                    }
                    return oj;
                })
                .collect(Collectors.toList());
    }

    private void taydennaModuulienNimet(Lops2019OpintojaksoDto opintojakso) {
        if (CollectionUtils.isEmpty(opintojakso.getModuulit())) {
            return;
        }

        List<KoodistoKoodiDto> koodit;
        try {
            koodit = koodistoService.getAll(KoodistoUriArvo.MODUULIKOODISTOLOPS2021);
        } catch (RestClientException e) {
            LOG.warn("Moduulien nimien haku koodistosta epäonnistui", e);
            return;
        }

        Map<String, KoodistoKoodiDto> kooditUriin = new HashMap<>();
        koodit.forEach(koodi -> kooditUriin.putIfAbsent(koodi.getKoodiUri(), koodi));
        for (Lops2019OpintojaksonModuuliDto moduuli : opintojakso.getModuulit()) {
            KoodistoKoodiDto koodi = kooditUriin.get(moduuli.getKoodiUri());
            if (koodi != null) {
                moduuli.setNimi(koodi.getNimi());
                moduuli.setKoodiArvo(koodi.getKoodiArvo());
            }
        }
    }

    @Override
    public Lops2019OpintojaksoDto getOne(Long opsId, Long opintojaksoId) {
        Lops2019Opintojakso opintojakso = getOpintojakso(opsId, opintojaksoId);
        Lops2019OpintojaksoDto result = mapper.map(opintojakso, Lops2019OpintojaksoDto.class);
        result.setLaajuus(getOpintojaksonLaajuus(opsId, result));
        if(result.getPaikallisetOpintojaksot() != null) {
            result.getPaikallisetOpintojaksot().forEach(paikallinenOpintojakso -> {
                paikallinenOpintojakso.setLaajuus(getOpintojaksonLaajuus(opsId, paikallinenOpintojakso));
            });
        }
        taydennaModuulienNimet(result);
        return result;
    }

    @Override
    public Lops2019OpintojaksoDto getTuotu(Long opsId, Long opintojaksoId) {
        if (getOpetussuunnitelma(opsId).getLops2019().getOpintojakso(opintojaksoId) != null) { // tarkistetaan onko opintojakso oma vai tuotu (opsId ei opintojakson oikean opsin id)
            return null;
        }
        Lops2019Opintojakso opintojakso = opintojaksoRepository.getOne(opintojaksoId);
        Opetussuunnitelma ops = opetussuunnitelmaRepository.findByLops2019OpintojaksotIdIn(Collections.singletonList(opintojakso.getId()));

        Lops2019OpintojaksoDto result = mapper.map(opintojakso, Lops2019OpintojaksoDto.class);
        result.setLaajuus(getOpintojaksonLaajuus(ops.getId(), result));
        if (result.getPaikallisetOpintojaksot() != null) {
            result.getPaikallisetOpintojaksot().forEach(paikallinenOpintojakso -> {
                paikallinenOpintojakso.setLaajuus(getOpintojaksonLaajuus(ops.getId(), paikallinenOpintojakso));
            });
        }
        taydennaModuulienNimet(result);
        return result;
    }

    @Override
    public OpetussuunnitelmaDto getOpintojaksonOpetussuunnitelma(Long opsId, Long opintojaksoId) {
        Opetussuunnitelma ops = opetussuunnitelmaRepository.findByLops2019OpintojaksotIdIn(Collections.singletonList(opintojaksoId));
        return mapper.map(ops, OpetussuunnitelmaDto.class);
    }

    @Override
    public Lops2019OpintojaksoDto addOpintojakso(
            Long opsId,
            Lops2019OpintojaksoDto opintojaksoDto
    ) {
        return this.addOpintojakso(opsId, opintojaksoDto, null);
    }

    @Override
    public Lops2019OpintojaksoDto addOpintojakso(
            Long opsId,
            Lops2019OpintojaksoDto opintojaksoDto,
            MuokkausTapahtuma tapahtuma
    ) {
        opintojaksoDto.setId(null);
        Opetussuunnitelma ops = getOpetussuunnitelma(opsId);
        Lops2019SisaltoDto peruste = lopsService.getPerusteSisalto(opsId);
        Set<fi.vm.sade.eperusteet.ylops.dto.peruste.lops2019.oppiaineet.moduuli.Lops2019ModuuliDto> loydetytModuulit
                = lopsService.getPerusteModuulit(opsId, opintojaksoDto.getModuulit().stream()
                .map(Lops2019OpintojaksonModuuliDto::getKoodiUri)
                .collect(Collectors.toSet()));

        List<Lops2019OppiaineKaikkiDto> oppiaineet = peruste.getOppiaineet();

        if (opintojaksoDto.getModuulit() != null && opintojaksoDto.getModuulit().size() != loydetytModuulit.size()) {
            throw new BusinessRuleViolationException("perusteen-moduulia-ei-olemassa");
        }

        if (opintojaksoDto.getOppiaineet() == null) {
            throw new BusinessRuleViolationException("perusteen-oppiainetta-ei-olemassa");
        }

        validointiService.tarkistaOpintojakso(opsId, opintojaksoDto);

        Set<String> opintojaksonOppiaineKoodit = opintojaksoDto.getOppiaineet().stream()
                .map(Lops2019OpintojaksonOppiaineDto::getKoodi)
                .collect(Collectors.toSet());

        opintojaksonOppiaineKoodit.addAll(
                lops2019OppiaineService.getAll(opsId, Lops2019PaikallinenOppiaineDto.class).stream()
                        .filter(paikallinen -> opintojaksonOppiaineKoodit.contains(paikallinen.getKoodi()))
                        .map(Lops2019PaikallinenOppiaineDto::getPerusteenOppiaineUri)
                        .collect(Collectors.toSet()));

        Set<Lops2019OppiaineKaikkiDto> perusteenOppiaineet
                = lopsService.getPerusteenOppiaineet(opsId, opintojaksonOppiaineKoodit);

        Set<String> oppiaineKoodit = Stream.concat(
                lops2019OppiaineService.getAll(ops.getId(), Lops2019PaikallinenOppiaineDto.class).stream()
                    .map(Lops2019PaikallinenOppiaineDto::getKoodi),
                perusteenOppiaineet.stream()
                        .flatMap(x -> Stream.concat(Stream.of(x), x.getOppimaarat().stream()))
                        .map(oa -> oa.getKoodi().getUri())
        ).collect(Collectors.toSet());

        if (!oppiaineKoodit.containsAll(opintojaksoDto.getOppiaineet().stream()
                .map(Lops2019OpintojaksonOppiaineDto::getKoodi)
                .collect(Collectors.toSet()))) {
            throw new BusinessRuleViolationException("oppiainetta-ei-ole");
        }

        if (perusteenOppiaineet.stream().anyMatch(oa -> !oa.getOppimaarat().isEmpty())) {
            throw new BusinessRuleViolationException("opintojaksoon-ei-voi-liittaa-abstraktia-oppiainetta");
        }

        { // Tarkistetaan että moduulit ovat oikeista oppiaineista
            Set<String> moduulikoodit = loydetytModuulit.stream()
                    .map(Lops2019ModuuliBaseDto::getKoodi)
                    .map(KoodiDto::getUri)
                    .collect(Collectors.toSet());
            perusteenOppiaineet.forEach(oa -> {
                moduulikoodit.removeAll(oa.getModuulit().stream()
                        .map(Lops2019ModuuliBaseDto::getKoodi)
                        .map(KoodiDto::getUri)
                        .collect(Collectors.toSet()));
            });

            if (!moduulikoodit.isEmpty()) {
                throw new BusinessRuleViolationException("liitetyt-moduulit-tulee-loytya-opintojakson-oppiaineilta");
            }
        }

        Lops2019Opintojakso opintojakso = mapper.map(opintojaksoDto, Lops2019Opintojakso.class);
        opintojakso = opintojaksoRepository.save(opintojakso);
        ops.getLops2019().addOpintojakso(opintojakso);
        Lops2019OpintojaksoDto result = mapper.map(opintojakso, Lops2019OpintojaksoDto.class);
        result.setLaajuus(getOpintojaksonLaajuus(opsId, result));

        muokkaustietoService.addOpsMuokkausTieto(opsId,
                opintojakso,
                tapahtuma != null ? tapahtuma : MuokkausTapahtuma.LUONTI);
        return result;
    }

    @Override
    public Lops2019OpintojaksoDto updateOpintojakso(
            Long opsId,
            Long opintojaksoId,
            UpdateWrapperDto<Lops2019OpintojaksoDto> opintojaksoDto
    ) {
        return this.updateOpintojakso(opsId, opintojaksoId, opintojaksoDto, null);
    }

    @Override
    public Lops2019OpintojaksoDto updateOpintojakso(
            Long opsId,
            Long opintojaksoId,
            UpdateWrapperDto<Lops2019OpintojaksoDto> opintojaksoDto,
            MuokkausTapahtuma tapahtuma
    ) {
        Opetussuunnitelma ops = getOpetussuunnitelma(opsId);
        validointiService.tarkistaOpintojakso(ops.getId(), opintojaksoDto.getData());

        opintojaksoDto.getData().setId(opintojaksoId);
        Lops2019Opintojakso opintojakso = getOpintojakso(opsId, opintojaksoId);
        opintojakso = mapper.map(opintojaksoDto.getData(), opintojakso);
        opintojakso.updateMuokkaustiedot();
        opintojakso = opintojaksoRepository.save(opintojakso);
        Lops2019OpintojaksoDto result = mapper.map(opintojakso, Lops2019OpintojaksoDto.class);
        result.setLaajuus(getOpintojaksonLaajuus(opsId, result));

        muokkaustietoService.addOpsMuokkausTieto(opsId,
                opintojakso,
                tapahtuma != null ? tapahtuma : MuokkausTapahtuma.PAIVITYS);
        return result;
    }

    @Override
    public void removeOne(Long opsId, Long opintojaksoId) {
        Opetussuunnitelma ops = getOpetussuunnitelma(opsId);
        Lops2019OpintojaksoDto tuotuDto = getTuotu(opsId, opintojaksoId);
        if (tuotuDto != null) {
            Lops2019Opintojakso tuotu = mapper.map(tuotuDto, Lops2019Opintojakso.class);
            poistoService.remove(ops, tuotu, PoistetunTyyppi.TUOTU_OPINTOJAKSO);
            muokkaustietoService.addOpsMuokkausTieto(opsId, tuotu, MuokkausTapahtuma.POISTO);
        }
        else {
            Lops2019Opintojakso opintojakso = getOpintojakso(opsId, opintojaksoId);
            poistoService.remove(ops, opintojakso);
            opintojakso.updateMuokkaustiedot();
            ops.getLops2019().getOpintojaksot().remove(opintojakso);
            muokkaustietoService.addOpsMuokkausTieto(opsId, opintojakso, MuokkausTapahtuma.POISTO);
        }
    }

    @Override
    public List<RevisionDto> getVersions(Long opsId, Long opintojaksoId) {
        getOpintojakso(opsId, opintojaksoId);
        return mapper.mapAsList(opintojaksoRepository.getRevisions(opintojaksoId), RevisionDto.class).stream()
                .peek(rev -> {
                    String nimi = kayttajanTietoService.haeKayttajanimi(rev.getMuokkaajaOid());
                    rev.setNimi(nimi);
                })
                .collect(Collectors.toList());
    }

    @Override
    public Lops2019OpintojaksoDto getVersion(Long opsId, Long opintojaksoId, Integer versio) {
        getOpintojakso(opsId, opintojaksoId);
        Lops2019Opintojakso revision = opintojaksoRepository.findRevision(opintojaksoId, versio);
        Lops2019OpintojaksoDto result = mapper.map(revision, Lops2019OpintojaksoDto.class);
        taydennaModuulienNimet(result);
        return result;
    }

    @Override
    public Lops2019OpintojaksoDto revertTo(Long opsId, Long opintojaksoId, Integer versio) {
        getOpintojakso(opsId, opintojaksoId);
        Lops2019Opintojakso revision = opintojaksoRepository.findRevision(opintojaksoId, versio);
        Lops2019OpintojaksoDto dto = mapper.map(revision, Lops2019OpintojaksoDto.class);
        UpdateWrapperDto<Lops2019OpintojaksoDto> wrapperDto = new UpdateWrapperDto<>();
        wrapperDto.setData(dto);
        return updateOpintojakso(opsId, opintojaksoId, wrapperDto, MuokkausTapahtuma.PALAUTUS);
    }

    @Override
    public Lops2019OpintojaksoPerusteDto getOpintojaksonPeruste(Long opsId, Long opintojaksoId) {
        Lops2019Opintojakso opintojakso = getOpintojakso(opsId, opintojaksoId);
        Lops2019OpintojaksoPerusteDto opintojaksoPerusteDto = new Lops2019OpintojaksoPerusteDto();
        opintojaksoPerusteDto.setModuulit(opintojakso.getModuulit().stream()
                .map(Lops2019OpintojaksonModuuli::getKoodiUri)
                .map(koodi -> lopsService.getPerusteModuuli(opsId, koodi))
                .collect(Collectors.toList()));
        return opintojaksoPerusteDto;
    }

}
