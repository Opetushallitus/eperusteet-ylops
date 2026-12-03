package fi.vm.sade.eperusteet.ylops.service.tpo;

import fi.vm.sade.eperusteet.ylops.domain.KoulutusTyyppi;
import fi.vm.sade.eperusteet.ylops.domain.KoulutustyyppiToteutus;
import fi.vm.sade.eperusteet.ylops.domain.LaajuusYksikko;
import fi.vm.sade.eperusteet.ylops.domain.Tila;
import fi.vm.sade.eperusteet.ylops.domain.Tyyppi;
import fi.vm.sade.eperusteet.ylops.domain.sisalto.SisaltoTyyppi;
import fi.vm.sade.eperusteet.ylops.domain.sisalto.SisaltoViite;
import fi.vm.sade.eperusteet.ylops.domain.teksti.Kieli;
import fi.vm.sade.eperusteet.ylops.domain.tpo.TavoitealueValinta;
import fi.vm.sade.eperusteet.ylops.dto.Reference;
import fi.vm.sade.eperusteet.ylops.dto.export.OpetussuunnitelmaExportTpoDto;
import fi.vm.sade.eperusteet.ylops.dto.koodisto.KoodistoDto;
import fi.vm.sade.eperusteet.ylops.dto.koodisto.OrganisaatioDto;
import fi.vm.sade.eperusteet.ylops.dto.navigation.NavigationNodeDto;
import fi.vm.sade.eperusteet.ylops.dto.navigation.NavigationType;
import fi.vm.sade.eperusteet.ylops.dto.ops.OpetussuunnitelmaDto;
import fi.vm.sade.eperusteet.ylops.dto.ops.OpetussuunnitelmaLuontiDto;
import fi.vm.sade.eperusteet.ylops.dto.ops.VapaatekstiPaikallinentarkennusDto;
import fi.vm.sade.eperusteet.ylops.dto.peruste.tpo.PerusteTavoiteAlueDto;
import fi.vm.sade.eperusteet.ylops.dto.peruste.tpo.TpoPerusteenTaiteenalaDto;
import fi.vm.sade.eperusteet.ylops.dto.peruste.tpo.TpoPerusteenTaiteenalaVaiheDto;
import fi.vm.sade.eperusteet.ylops.dto.sisalto.SisaltoViiteExportDto;
import fi.vm.sade.eperusteet.ylops.dto.teksti.LokalisoituTekstiDto;
import fi.vm.sade.eperusteet.ylops.dto.teksti.TekstiKappaleDto;
import fi.vm.sade.eperusteet.ylops.dto.sisalto.SisaltoViiteKevytDto;
import fi.vm.sade.eperusteet.ylops.dto.tpo.TaiteenOpintokokonaisuusDto;
import fi.vm.sade.eperusteet.ylops.dto.tpo.TaiteenalaDto;
import fi.vm.sade.eperusteet.ylops.dto.tpo.TaiteenalaKevytDto;
import fi.vm.sade.eperusteet.ylops.dto.tpo.TaiteenalanVaiheDto;
import fi.vm.sade.eperusteet.ylops.dto.tpo.TavoitealueValintaDto;
import fi.vm.sade.eperusteet.ylops.dto.tpo.TpoTekstikappaleDto;
import fi.vm.sade.eperusteet.ylops.dto.tpo.export.TaiteenOpintokokonaisuusExportDto;
import fi.vm.sade.eperusteet.ylops.dto.tpo.export.TpoSisaltoExportDto;
import fi.vm.sade.eperusteet.ylops.repository.sisalto.SisaltoViiteRepository;
import fi.vm.sade.eperusteet.ylops.service.exception.BusinessRuleViolationException;
import fi.vm.sade.eperusteet.ylops.service.exception.NotExistsException;
import fi.vm.sade.eperusteet.ylops.service.ops.NavigationBuilder;
import fi.vm.sade.eperusteet.ylops.service.ops.OpetussuunnitelmaService;
import fi.vm.sade.eperusteet.ylops.service.ops.OpsDispatcher;
import fi.vm.sade.eperusteet.ylops.service.ops.OpsExport;
import fi.vm.sade.eperusteet.ylops.service.ops.ValidointiService;
import fi.vm.sade.eperusteet.ylops.service.util.Validointi;
import fi.vm.sade.eperusteet.ylops.test.AbstractIntegrationTest;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static fi.vm.sade.eperusteet.ylops.test.util.TestUtils.lt;
import static fi.vm.sade.eperusteet.ylops.test.util.TestUtils.uniikkiString;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Transactional
public class TaiteenperusopetusServiceIT extends AbstractIntegrationTest {

    private static final Long MUSIIKKI = 9101L;
    private static final Long TANSSI = 9201L;
    private static final Long MUSIIKKI_VAIHE = 9111L;
    private static final Long TAVOITEALUE_1 = 9121L;
    private static final Long TAVOITEALUE_2 = 9122L;
    private static final Long TANSSI_TAVOITEALUE = 9221L;
    private static final String OTSIKKO_1 = "tavoitealue_1";
    private static final String TAVOITE_1 = "tavoite_1";
    private static final String OTSIKKO_2 = "tavoitealue_2";
    private static final Long VAPAATEKSTI = 9131L;
    private static final Long MUSIIKKI_TEKSTIKAPPALE = 9151L;
    private static final Long MUSIIKKI_ALATEKSTIKAPPALE = 9152L;
    private static final Long MUSIIKKI_TEKSTIKAPPALE_VAIHEEN_JALKEEN = 9153L;

    @Autowired
    private TaiteenperusopetusService taiteenperusopetusService;

    @Autowired
    private OpetussuunnitelmaService opetussuunnitelmaService;

    @Autowired
    private SisaltoViiteRepository sisaltoViiteRepository;

    @Autowired
    private OpsDispatcher dispatcher;

    @Autowired
    private ValidointiService validointiService;

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    public void testPerusteenTaiteenalat() {
        OpetussuunnitelmaDto ops = createTpoOps(Collections.emptyList());
        List<TpoPerusteenTaiteenalaDto> perusteTaiteenalat = taiteenperusopetusService.getPerusteTaiteenalat(ops.getId());
        assertThat(perusteTaiteenalat).extracting(TpoPerusteenTaiteenalaDto::getId).containsExactly(MUSIIKKI, TANSSI);
        assertThat(perusteTaiteenalat.get(0).getKasvatus().getTeksti().get(Kieli.FI)).isEqualTo("<p>Musiikin kasvatus</p>");
        assertThat(perusteTaiteenalat.get(0).getVaiheet()).hasSize(1);

        TpoPerusteenTaiteenalaVaiheDto vaihe = taiteenperusopetusService.getPerusteVaihe(ops.getId(), MUSIIKKI_VAIHE);
        assertThat(vaihe.getLaajuus()).isEqualTo(500);
        assertThat(vaihe.getLaajuusYksikko()).isEqualTo(LaajuusYksikko.OPETUSTUNTI);
        assertThat(vaihe.getTavoitealueet()).extracting("id").containsExactly(TAVOITEALUE_1, TAVOITEALUE_2);
        assertThat(vaihe.getVapaatTekstit()).hasSize(1);
    }

    @Test
    public void testLuontiValituillaTaiteenaloilla() {
        OpetussuunnitelmaDto ops = createTpoOps(Collections.singletonList(MUSIIKKI));
        assertThat(ops.getToteutus()).isEqualTo(KoulutustyyppiToteutus.TPO2026);

        List<TaiteenalaKevytDto> taiteenalat = taiteenperusopetusService.getTaiteenalat(ops.getId());
        assertThat(taiteenalat).hasSize(1);
        assertThat(taiteenalat.get(0).getPerusteenTaiteenalaId()).isEqualTo(MUSIIKKI);
        assertThat(taiteenalat.get(0).getNimi().get(Kieli.FI)).isEqualTo("Musiikki");
        assertThat(taiteenalat.get(0).getVaiheet()).hasSize(1);
        assertThat(taiteenalat.get(0).getVaiheet().get(0).getPerusteenTaiteenalaVaiheId()).isEqualTo(MUSIIKKI_VAIHE);

        TaiteenalanVaiheDto vaihe = taiteenperusopetusService.getVaihe(ops.getId(), taiteenalat.get(0).getVaiheet().get(0).getId());
        assertThat(vaihe.getVapaatTekstit()).extracting(VapaatekstiPaikallinentarkennusDto::getPerusteenVapaaTekstiId)
                .containsExactly(VAPAATEKSTI);
        assertThat(vaihe.getPerusteenVaihe().getTavoitealueet()).hasSize(2);
    }

    @Test
    public void testTaiteenalatEivatOleTekstipuussa() {
        OpetussuunnitelmaDto ops = createTpoOps(Collections.singletonList(MUSIIKKI));
        assertThat(ops.getTekstit().getLapset()).hasSize(1);
        assertThat(ops.getTekstit().getLapset().get(0).getTekstiKappale().getNimi().get(Kieli.FI)).isEqualTo("Teksti");
    }

    @Test
    public void testRakennePerusteenJarjestyksessa() {
        OpetussuunnitelmaDto ops = createTpoOps(Arrays.asList(TANSSI, MUSIIKKI));

        SisaltoViiteKevytDto rakenne = taiteenperusopetusService.getRakenne(ops.getId());
        assertThat(rakenne.getTyyppi()).isEqualTo(SisaltoTyyppi.JUURI);
        assertThat(rakenne.getLapset()).extracting(SisaltoViiteKevytDto::getPerusteenOsaId).containsExactly(MUSIIKKI, TANSSI);

        SisaltoViiteKevytDto musiikki = rakenne.getLapset().get(0);
        assertThat(musiikki.getLapset()).extracting(SisaltoViiteKevytDto::getTyyppi)
                .containsExactly(SisaltoTyyppi.TEKSTIKAPPALE, SisaltoTyyppi.TAITEENALAN_VAIHE, SisaltoTyyppi.TEKSTIKAPPALE);
        assertThat(musiikki.getLapset()).extracting(SisaltoViiteKevytDto::getPerusteenOsaId)
                .containsExactly(MUSIIKKI_TEKSTIKAPPALE, MUSIIKKI_VAIHE, MUSIIKKI_TEKSTIKAPPALE_VAIHEEN_JALKEEN);
        assertThat(musiikki.getLapset().get(0).getLapset()).extracting(SisaltoViiteKevytDto::getPerusteenOsaId)
                .containsExactly(MUSIIKKI_ALATEKSTIKAPPALE);
        assertThat(musiikki.getLapset()).extracting(lapsi -> lapsi.getNimi().get(Kieli.FI))
                .containsExactly("Musiikin opetuksen toteuttaminen", "Yleinen oppimäärä", "Musiikin oppimisen arviointi");
        assertThat(musiikki.getLapset()).noneMatch(SisaltoViiteKevytDto::isPerusteestaPoistettu);

        assertThat(taiteenperusopetusService.getRakenne(ops.getId()).getLapset().get(0).getLapset()).hasSize(3);
    }

    @Test
    public void testSynkronointiLisaaPerusteenUudetOsatOikeaanKohtaan() {
        OpetussuunnitelmaDto ops = createTpoOps(Collections.singletonList(MUSIIKKI));
        assertThat(taiteenperusopetusService.onkoPuuttuviaSisaltoja(ops.getId())).isFalse();
        SisaltoViiteKevytDto musiikki = taiteenperusopetusService.getRakenne(ops.getId()).getLapset().get(0);
        Long ensimmainenId = musiikki.getLapset().get(0).getId();
        Long vaiheId = musiikki.getLapset().get(1).getId();

        SisaltoViite taiteenala = sisaltoViiteRepository.findOne(musiikki.getId());
        taiteenala.removeLapsi(taiteenala.getLapset().get(2));
        taiteenala.removeLapsi(taiteenala.getLapset().get(0));
        entityManager.flush();

        assertThat(taiteenperusopetusService.getRakenne(ops.getId()).getLapset().get(0).getLapset())
                .extracting(SisaltoViiteKevytDto::getPerusteenOsaId)
                .containsExactly(MUSIIKKI_VAIHE);
        assertThat(taiteenperusopetusService.onkoPuuttuviaSisaltoja(ops.getId())).isTrue();

        taiteenperusopetusService.lisaaPuuttuvatSisallot(ops.getId());
        assertThat(taiteenperusopetusService.onkoPuuttuviaSisaltoja(ops.getId())).isFalse();

        SisaltoViiteKevytDto synkronoitu = taiteenperusopetusService.getRakenne(ops.getId()).getLapset().get(0);
        assertThat(synkronoitu.getLapset()).extracting(SisaltoViiteKevytDto::getPerusteenOsaId)
                .containsExactly(MUSIIKKI_TEKSTIKAPPALE, MUSIIKKI_VAIHE, MUSIIKKI_TEKSTIKAPPALE_VAIHEEN_JALKEEN);
        assertThat(synkronoitu.getLapset().get(0).getId()).isNotEqualTo(ensimmainenId);
        assertThat(synkronoitu.getLapset().get(0).getLapset()).hasSize(1);
        assertThat(synkronoitu.getLapset().get(1).getId()).isEqualTo(vaiheId);
    }

    @Test
    public void testTaiteenalanLisaysJaPaivitys() {
        OpetussuunnitelmaDto ops = createTpoOps(Collections.singletonList(MUSIIKKI));

        assertThatThrownBy(() -> taiteenperusopetusService.addTaiteenalat(ops.getId(), Collections.singletonList(MUSIIKKI)))
                .isInstanceOf(BusinessRuleViolationException.class)
                .hasMessage("taiteenala-on-jo-lisatty");

        List<TaiteenalaKevytDto> taiteenalat = taiteenperusopetusService.addTaiteenalat(ops.getId(), Collections.singletonList(TANSSI));
        assertThat(taiteenalat).extracting(TaiteenalaKevytDto::getPerusteenTaiteenalaId).containsExactly(MUSIIKKI, TANSSI);

        Long taiteenalaId = taiteenalat.get(0).getId();
        TaiteenalaDto taiteenala = taiteenperusopetusService.getTaiteenala(ops.getId(), taiteenalaId);
        assertThat(taiteenala.getPerusteenTaiteenala().getTeksti().get(Kieli.FI)).isEqualTo("<p>Musiikin kuvaus</p>");
        taiteenala.setPaikallinenTarkennus(lt("Paikallinen musiikki"));
        taiteenala = taiteenperusopetusService.updateTaiteenala(ops.getId(), taiteenalaId, taiteenala);
        assertThat(taiteenala.getPaikallinenTarkennus().get(Kieli.FI)).isEqualTo("Paikallinen musiikki");

        Long vaiheId = taiteenala.getVaiheet().get(0).getId();
        TaiteenalanVaiheDto vaihe = taiteenperusopetusService.getVaihe(ops.getId(), vaiheId);
        vaihe.getVapaatTekstit().get(0).setPaikallinenTarkennus(lt("Vapaan tekstin tarkennus"));
        vaihe = taiteenperusopetusService.updateVaihe(ops.getId(), vaiheId, vaihe);
        assertThat(vaihe.getVapaatTekstit().get(0).getPaikallinenTarkennus().get(Kieli.FI)).isEqualTo("Vapaan tekstin tarkennus");

        taiteenperusopetusService.removeTaiteenala(ops.getId(), taiteenalat.get(1).getId());
        assertThat(taiteenperusopetusService.getTaiteenalat(ops.getId())).hasSize(1);

        assertThatThrownBy(() -> taiteenperusopetusService.getVaihe(ops.getId(), taiteenalaId))
                .isInstanceOf(NotExistsException.class);
        OpetussuunnitelmaDto toinen = createTpoOps(Collections.singletonList(MUSIIKKI));
        assertThatThrownBy(() -> taiteenperusopetusService.getTaiteenala(toinen.getId(), taiteenalaId))
                .isInstanceOf(NotExistsException.class);
    }

    @Test
    public void testTaiteenalanTekstikappale() {
        OpetussuunnitelmaDto ops = createTpoOps(Collections.singletonList(MUSIIKKI));
        SisaltoViiteKevytDto musiikki = taiteenperusopetusService.getRakenne(ops.getId()).getLapset().get(0);
        Long tekstikappaleId = musiikki.getLapset().get(0).getId();

        TpoTekstikappaleDto tekstikappale = taiteenperusopetusService.getTekstikappale(ops.getId(), tekstikappaleId);
        assertThat(tekstikappale.getPerusteenOsaId()).isEqualTo(MUSIIKKI_TEKSTIKAPPALE);
        assertThat(tekstikappale.getTaiteenalaId()).isEqualTo(musiikki.getId());
        assertThat(tekstikappale.isNaytaPerusteenTeksti()).isTrue();
        assertThat(tekstikappale.isPerusteestaPoistettu()).isFalse();
        assertThat(tekstikappale.getAlkuperaiset()).isEmpty();
        assertThat(tekstikappale.getTekstiKappale().getNimi().get(Kieli.FI)).isEqualTo("Musiikin opetuksen toteuttaminen");
        assertThat(tekstikappale.getPerusteenTekstikappale().getTeksti().get(Kieli.FI))
                .isEqualTo("<p>Musiikin opetuksen toteuttamisen kuvaus</p>");

        tekstikappale.getTekstiKappale().setTeksti(lt("Tarkennus"));
        tekstikappale.getTekstiKappale().setNimi(lt("Nimeä ei voi muuttaa"));
        tekstikappale.setPiilotettu(true);
        tekstikappale = taiteenperusopetusService.updateTekstikappale(ops.getId(), tekstikappaleId, tekstikappale);
        assertThat(tekstikappale.getTekstiKappale().getTeksti().get(Kieli.FI)).isEqualTo("Tarkennus");
        assertThat(tekstikappale.getTekstiKappale().getNimi().get(Kieli.FI)).isEqualTo("Musiikin opetuksen toteuttaminen");
        assertThat(tekstikappale.isPiilotettu()).isTrue();
        assertThat(taiteenperusopetusService.getTekstikappaleVersiot(ops.getId(), tekstikappaleId)).isNotNull();

        assertThatThrownBy(() -> taiteenperusopetusService.removeTekstikappale(ops.getId(), tekstikappaleId))
                .isInstanceOf(BusinessRuleViolationException.class)
                .hasMessage("pakollista-tekstikappaletta-ei-voi-poistaa");

        SisaltoViiteExportDto exportMusiikki = taiteenperusopetusService.getExportSisalto(ops.getId()).getSisalto().getLapset().get(0);
        assertThat(exportMusiikki.getLapset()).extracting(SisaltoViiteExportDto::getPerusteenOsaId)
                .containsExactly(MUSIIKKI_VAIHE, MUSIIKKI_TEKSTIKAPPALE_VAIHEEN_JALKEEN);
    }

    @Test
    public void testPerusteestaPoistettuTekstikappale() {
        OpetussuunnitelmaDto ops = createTpoOps(Collections.singletonList(MUSIIKKI));
        SisaltoViiteKevytDto musiikki = taiteenperusopetusService.getRakenne(ops.getId()).getLapset().get(0);
        Long alatekstiId = musiikki.getLapset().get(0).getLapset().get(0).getId();

        TpoTekstikappaleDto alateksti = taiteenperusopetusService.getTekstikappale(ops.getId(), alatekstiId);
        alateksti.getTekstiKappale().setTeksti(lt("Tarkennus säilyy"));
        taiteenperusopetusService.updateTekstikappale(ops.getId(), alatekstiId, alateksti);

        Long poistettuPerusteenOsa = 99999L;
        entityManager.flush();
        entityManager.createNativeQuery("update sisaltoviite set perusteen_osa_id = :osa where id = :id")
                .setParameter("osa", poistettuPerusteenOsa)
                .setParameter("id", alatekstiId)
                .executeUpdate();
        entityManager.clear();

        assertThat(taiteenperusopetusService.onkoPuuttuviaSisaltoja(ops.getId())).isTrue();
        taiteenperusopetusService.lisaaPuuttuvatSisallot(ops.getId());

        SisaltoViiteKevytDto toteuttaminen = taiteenperusopetusService.getRakenne(ops.getId()).getLapset().get(0).getLapset().get(0);
        assertThat(toteuttaminen.getLapset()).extracting(SisaltoViiteKevytDto::getPerusteenOsaId)
                .containsExactly(MUSIIKKI_ALATEKSTIKAPPALE, poistettuPerusteenOsa);
        assertThat(toteuttaminen.getLapset()).extracting(SisaltoViiteKevytDto::isPerusteestaPoistettu)
                .containsExactly(false, true);

        alateksti = taiteenperusopetusService.getTekstikappale(ops.getId(), alatekstiId);
        assertThat(alateksti.isPerusteestaPoistettu()).isTrue();
        assertThat(alateksti.getPerusteenTekstikappale()).isNull();
        assertThat(alateksti.getTekstiKappale().getTeksti().get(Kieli.FI)).isEqualTo("Tarkennus säilyy");

        NavigationNodeDto navi = dispatcher.get(ops.getToteutus(), NavigationBuilder.class).buildNavigation(ops.getId());
        NavigationNodeDto poistettuNode = lapsiTyypilla(lapsiTyypilla(navi, NavigationType.taiteenala), NavigationType.tpo_tekstikappale)
                .getChildren().stream()
                .filter(node -> node.getId().equals(alatekstiId))
                .findFirst().orElseThrow();
        assertThat(poistettuNode.getMeta()).containsEntry("perusteestaPoistettu", true);

        taiteenperusopetusService.removeTekstikappale(ops.getId(), alatekstiId);
        assertThat(taiteenperusopetusService.getRakenne(ops.getId()).getLapset().get(0).getLapset().get(0).getLapset())
                .extracting(SisaltoViiteKevytDto::getPerusteenOsaId)
                .containsExactly(MUSIIKKI_ALATEKSTIKAPPALE);
    }

    @Test
    public void testPaikallinenTekstikappale() {
        OpetussuunnitelmaDto ops = createTpoOps(Arrays.asList(MUSIIKKI, TANSSI));
        SisaltoViiteKevytDto rakenne = taiteenperusopetusService.getRakenne(ops.getId());
        Long musiikkiId = rakenne.getLapset().get(0).getId();
        Long tanssiId = rakenne.getLapset().get(1).getId();
        Long perusteenTekstiId = rakenne.getLapset().get(0).getLapset().get(0).getId();

        TpoTekstikappaleDto uusi = new TpoTekstikappaleDto();
        uusi.setTekstiKappale(new TekstiKappaleDto());
        uusi.getTekstiKappale().setNimi(lt("Oma tekstikappale"));
        TpoTekstikappaleDto lisatty = taiteenperusopetusService.addTekstikappale(ops.getId(), musiikkiId, null, uusi);
        assertThat(lisatty.getPerusteenOsaId()).isNull();
        assertThat(lisatty.getTaiteenalaId()).isEqualTo(musiikkiId);
        assertThat(lisatty.getPerusteenTekstikappale()).isNull();
        assertThat(lisatty.isPerusteestaPoistettu()).isFalse();
        assertThat(lisatty.getTekstiKappale().getNimi().get(Kieli.FI)).isEqualTo("Oma tekstikappale");

        uusi.getTekstiKappale().setNimi(lt("Oma alakappale"));
        TpoTekstikappaleDto alakappale = taiteenperusopetusService.addTekstikappale(ops.getId(), musiikkiId, perusteenTekstiId, uusi);

        SisaltoViiteKevytDto musiikki = taiteenperusopetusService.getRakenne(ops.getId()).getLapset().get(0);
        assertThat(musiikki.getLapset()).extracting(SisaltoViiteKevytDto::getId).last().isEqualTo(lisatty.getId());
        assertThat(musiikki.getLapset().get(0).getLapset()).extracting(SisaltoViiteKevytDto::getId)
                .containsExactly(musiikki.getLapset().get(0).getLapset().get(0).getId(), alakappale.getId());
        assertThat(musiikki.getLapset()).noneMatch(SisaltoViiteKevytDto::isPerusteestaPoistettu);

        assertThatThrownBy(() -> taiteenperusopetusService.addTekstikappale(ops.getId(), tanssiId, perusteenTekstiId, uusi))
                .isInstanceOf(NotExistsException.class);

        lisatty.getTekstiKappale().setNimi(lt("Uusi nimi"));
        lisatty.getTekstiKappale().setTeksti(lt("Oma teksti"));
        lisatty = taiteenperusopetusService.updateTekstikappale(ops.getId(), lisatty.getId(), lisatty);
        assertThat(lisatty.getTekstiKappale().getNimi().get(Kieli.FI)).isEqualTo("Uusi nimi");
        assertThat(lisatty.getTekstiKappale().getTeksti().get(Kieli.FI)).isEqualTo("Oma teksti");

        assertThat(taiteenperusopetusService.onkoPuuttuviaSisaltoja(ops.getId())).isFalse();
        taiteenperusopetusService.lisaaPuuttuvatSisallot(ops.getId());
        assertThat(taiteenperusopetusService.getRakenne(ops.getId()).getLapset().get(0).getLapset())
                .extracting(SisaltoViiteKevytDto::getId).contains(lisatty.getId());

        SisaltoViiteExportDto exportMusiikki = taiteenperusopetusService.getExportSisalto(ops.getId()).getSisalto().getLapset().get(0);
        Long lisattyId = lisatty.getId();
        assertThat(exportMusiikki.getLapset()).anyMatch(lapsi -> lapsi.getId().equals(lisattyId)
                && lapsi.getTekstiKappale().getNimi().get(Kieli.FI).equals("Uusi nimi"));

        taiteenperusopetusService.removeTekstikappale(ops.getId(), lisattyId);
        taiteenperusopetusService.removeTekstikappale(ops.getId(), alakappale.getId());
        SisaltoViiteKevytDto jalkeen = taiteenperusopetusService.getRakenne(ops.getId()).getLapset().get(0);
        assertThat(jalkeen.getLapset()).extracting(SisaltoViiteKevytDto::getPerusteenOsaId)
                .containsExactly(MUSIIKKI_TEKSTIKAPPALE, MUSIIKKI_VAIHE, MUSIIKKI_TEKSTIKAPPALE_VAIHEEN_JALKEEN);
        assertThat(jalkeen.getLapset().get(0).getLapset()).hasSize(1);
    }

    @Test
    public void testPaikallinenTekstikappaleKopioidaanPohjasta() {
        OpetussuunnitelmaDto pohja = createTpoPohja();
        taiteenperusopetusService.addTaiteenalat(pohja.getId(), Collections.singletonList(MUSIIKKI));
        Long pohjanMusiikkiId = taiteenperusopetusService.getRakenne(pohja.getId()).getLapset().get(0).getId();
        TpoTekstikappaleDto uusi = new TpoTekstikappaleDto();
        uusi.setTekstiKappale(new TekstiKappaleDto());
        uusi.getTekstiKappale().setNimi(lt("Pohjan oma kappale"));
        taiteenperusopetusService.addTekstikappale(pohja.getId(), pohjanMusiikkiId, null, uusi);

        OpetussuunnitelmaDto ops = createTpoOps(pohja, Collections.singletonList(MUSIIKKI));
        SisaltoViiteKevytDto musiikki = taiteenperusopetusService.getRakenne(ops.getId()).getLapset().get(0);
        assertThat(musiikki.getLapset()).extracting(lapsi -> lapsi.getNimi().get(Kieli.FI)).contains("Pohjan oma kappale");
    }

    @Test
    public void testPerusteestaPoistettuVaihe() {
        OpetussuunnitelmaDto ops = createTpoOps(Collections.singletonList(MUSIIKKI));
        Long vaiheId = taiteenperusopetusService.getTaiteenalat(ops.getId()).get(0).getVaiheet().get(0).getId();

        assertThatThrownBy(() -> taiteenperusopetusService.removeVaihe(ops.getId(), vaiheId))
                .isInstanceOf(BusinessRuleViolationException.class)
                .hasMessage("perusteen-vaihetta-ei-voi-poistaa");

        entityManager.flush();
        entityManager.createNativeQuery("update sisaltoviite set perusteen_osa_id = 99999 where id = :id")
                .setParameter("id", vaiheId)
                .executeUpdate();
        entityManager.clear();

        assertThat(taiteenperusopetusService.getVaihe(ops.getId(), vaiheId).getPerusteenVaihe()).isNull();

        taiteenperusopetusService.removeVaihe(ops.getId(), vaiheId);
        assertThat(taiteenperusopetusService.getRakenne(ops.getId()).getLapset().get(0).getLapset())
                .extracting(SisaltoViiteKevytDto::getId)
                .doesNotContain(vaiheId);
    }

    @Test
    public void testTaiteenalatKopioidaanPohjasta() {
        OpetussuunnitelmaDto pohja = createTpoPohja();
        taiteenperusopetusService.addTaiteenalat(pohja.getId(), Collections.singletonList(MUSIIKKI));
        SisaltoViiteKevytDto pohjanMusiikki = taiteenperusopetusService.getRakenne(pohja.getId()).getLapset().get(0);
        Long pohjanTekstiId = pohjanMusiikki.getLapset().get(0).getId();
        TpoTekstikappaleDto pohjanTeksti = taiteenperusopetusService.getTekstikappale(pohja.getId(), pohjanTekstiId);
        pohjanTeksti.getTekstiKappale().setTeksti(lt("Pohjan tarkennus"));
        taiteenperusopetusService.updateTekstikappale(pohja.getId(), pohjanTekstiId, pohjanTeksti);

        OpetussuunnitelmaDto ops = createTpoOps(pohja, Collections.singletonList(MUSIIKKI));
        SisaltoViiteKevytDto musiikki = taiteenperusopetusService.getRakenne(ops.getId()).getLapset().get(0);
        assertThat(musiikki.getId()).isNotEqualTo(pohjanMusiikki.getId());
        assertThat(musiikki.getLapset()).extracting(SisaltoViiteKevytDto::getPerusteenOsaId)
                .containsExactly(MUSIIKKI_TEKSTIKAPPALE, MUSIIKKI_VAIHE, MUSIIKKI_TEKSTIKAPPALE_VAIHEEN_JALKEEN);

        TpoTekstikappaleDto kopio = taiteenperusopetusService.getTekstikappale(ops.getId(), musiikki.getLapset().get(0).getId());
        assertThat(kopio.getTekstiKappale().getTeksti().get(Kieli.FI)).isEqualTo("Pohjan tarkennus");
        assertThat(kopio.getAlkuperaiset()).extracting(teksti -> teksti.getTeksti().get(Kieli.FI))
                .containsExactly("Pohjan tarkennus");
    }

    @Test
    public void testOpintokokonaisuus() {
        OpetussuunnitelmaDto ops = createTpoOps(Collections.singletonList(MUSIIKKI));
        Long vaiheId = taiteenperusopetusService.getTaiteenalat(ops.getId()).get(0).getVaiheet().get(0).getId();

        TaiteenOpintokokonaisuusDto uusi = new TaiteenOpintokokonaisuusDto();
        uusi.setNimi(lt("Opintokokonaisuus"));
        uusi.setLaajuus(10L);
        uusi.setKeskeisetSisallot(lt("Keskeiset sisällöt"));
        uusi.setTavoitealueValinnat(Collections.singletonList(valinta(TANSSI_TAVOITEALUE, "tavoitealue_3")));
        assertThatThrownBy(() -> taiteenperusopetusService.addOpintokokonaisuus(ops.getId(), vaiheId, uusi))
                .isInstanceOf(BusinessRuleViolationException.class)
                .hasMessage("tavoitealue-ei-kuulu-vaiheeseen");

        uusi.setTavoitealueValinnat(Collections.singletonList(valinta(TAVOITEALUE_1, "tuntematon")));
        assertThatThrownBy(() -> taiteenperusopetusService.addOpintokokonaisuus(ops.getId(), vaiheId, uusi))
                .isInstanceOf(BusinessRuleViolationException.class)
                .hasMessage("tavoitealue-ei-kuulu-vaiheeseen");

        uusi.setTavoitealueValinnat(Arrays.asList(
                valinta(TAVOITEALUE_1, OTSIKKO_1),
                valinta(TAVOITEALUE_1, TAVOITE_1),
                valinta(TAVOITEALUE_2, OTSIKKO_2)));
        TaiteenOpintokokonaisuusDto ok = taiteenperusopetusService.addOpintokokonaisuus(ops.getId(), vaiheId, uusi);
        assertThat(ok.getId()).isNotNull();
        assertThat(ok.getTavoitealueValinnat()).containsExactlyInAnyOrder(
                valinta(TAVOITEALUE_1, OTSIKKO_1),
                valinta(TAVOITEALUE_1, TAVOITE_1),
                valinta(TAVOITEALUE_2, OTSIKKO_2));

        SisaltoViite solmu = sisaltoViiteRepository.findOne(ok.getId());
        assertThat(solmu.getTyyppi()).isEqualTo(SisaltoTyyppi.TAITEEN_OPINTOKOKONAISUUS);
        assertThat(solmu.getVanhempi().getId()).isEqualTo(vaiheId);

        entityManager.flush();
        entityManager.clear();

        ok.setNimi(lt("Muokattu"));
        ok.setTavoitealueValinnat(Collections.singletonList(valinta(TAVOITEALUE_2, OTSIKKO_2)));
        ok = taiteenperusopetusService.updateOpintokokonaisuus(ops.getId(), ok.getId(), ok);
        assertThat(ok.getNimi().get(Kieli.FI)).isEqualTo("Muokattu");
        assertThat(ok.getTavoitealueValinnat()).containsExactly(valinta(TAVOITEALUE_2, OTSIKKO_2));

        TaiteenalanVaiheDto vaihe = taiteenperusopetusService.getVaihe(ops.getId(), vaiheId);
        assertThat(vaihe.getOpintokokonaisuudet()).hasSize(1);
        assertThat(vaihe.getOpintokokonaisuudet().get(0).getTavoitealueValinnat()).containsExactly(valinta(TAVOITEALUE_2, OTSIKKO_2));

        SisaltoViiteExportDto exportVaihe = exportLapsi(taiteenperusopetusService.getExportSisalto(ops.getId()), SisaltoTyyppi.TAITEENALAN_VAIHE);
        assertThat(exportVaihe.getVaihe().getPerusteenVaihe()).isNotNull();
        assertThat(exportVaihe.getVaihe().getVapaatTekstit()).hasSize(1);
        assertThat(exportVaihe.getLapset()).hasSize(1);
        TaiteenOpintokokonaisuusExportDto exportOk = exportVaihe.getLapset().get(0).getOpintokokonaisuus();
        assertThat(exportOk.getKeskeisetSisallot().get(Kieli.FI)).isEqualTo("Keskeiset sisällöt");
        assertThat(exportOk.getTavoitealueValinnat()).containsExactly(valinta(TAVOITEALUE_2, OTSIKKO_2));
        assertThat(exportOk.getTavoitealueet()).extracting(PerusteTavoiteAlueDto::getId).containsExactly(TAVOITEALUE_2);
        assertThat(exportOk.getTavoitealueet().get(0).getTavoitteet()).isEmpty();

        taiteenperusopetusService.removeOpintokokonaisuus(ops.getId(), ok.getId());
        assertThat(taiteenperusopetusService.getVaihe(ops.getId(), vaiheId).getOpintokokonaisuudet()).isEmpty();
    }

    @Test
    public void testPerusteeltaPoistettuTavoitealue() {
        OpetussuunnitelmaDto ops = createTpoOps(Collections.singletonList(MUSIIKKI));
        Long vaiheId = taiteenperusopetusService.getTaiteenalat(ops.getId()).get(0).getVaiheet().get(0).getId();

        TaiteenOpintokokonaisuusDto uusi = new TaiteenOpintokokonaisuusDto();
        uusi.setNimi(lt("Opintokokonaisuus"));
        uusi.setTavoitealueValinnat(Collections.singletonList(valinta(TAVOITEALUE_1, OTSIKKO_1)));
        TaiteenOpintokokonaisuusDto ok = taiteenperusopetusService.addOpintokokonaisuus(ops.getId(), vaiheId, uusi);

        Long poistettu = 99999L;
        sisaltoViiteRepository.findOne(ok.getId()).getOpintokokonaisuus()
                .getTavoitealueValinnat().add(new TavoitealueValinta(poistettu, "poistettu"));
        entityManager.flush();

        ok = taiteenperusopetusService.getOpintokokonaisuus(ops.getId(), ok.getId());
        assertThat(ok.getTavoitealueValinnat()).containsExactlyInAnyOrder(
                valinta(TAVOITEALUE_1, OTSIKKO_1), valinta(poistettu, "poistettu"));

        ok.setNimi(lt("Tallennettu"));
        ok = taiteenperusopetusService.updateOpintokokonaisuus(ops.getId(), ok.getId(), ok);
        assertThat(ok.getTavoitealueValinnat()).containsExactlyInAnyOrder(
                valinta(TAVOITEALUE_1, OTSIKKO_1), valinta(poistettu, "poistettu"));

        ok.setTavoitealueValinnat(Collections.singletonList(valinta(TAVOITEALUE_1, OTSIKKO_1)));
        ok = taiteenperusopetusService.updateOpintokokonaisuus(ops.getId(), ok.getId(), ok);
        assertThat(ok.getTavoitealueValinnat()).containsExactly(valinta(TAVOITEALUE_1, OTSIKKO_1));

        TaiteenOpintokokonaisuusDto lisays = ok;
        lisays.setTavoitealueValinnat(Arrays.asList(valinta(TAVOITEALUE_1, OTSIKKO_1), valinta(poistettu, "poistettu")));
        assertThatThrownBy(() -> taiteenperusopetusService.updateOpintokokonaisuus(ops.getId(), lisays.getId(), lisays))
                .isInstanceOf(BusinessRuleViolationException.class);
    }

    @Test
    public void testNavigaatioJaExport() {
        OpetussuunnitelmaDto ops = createTpoOps(Collections.singletonList(MUSIIKKI));
        TaiteenalaKevytDto taiteenala = taiteenperusopetusService.getTaiteenalat(ops.getId()).get(0);
        Long vaiheId = taiteenala.getVaiheet().get(0).getId();
        TaiteenOpintokokonaisuusDto uusi = new TaiteenOpintokokonaisuusDto();
        uusi.setNimi(lt("Opintokokonaisuus"));
        uusi.setTavoitealueValinnat(Arrays.asList(valinta(TAVOITEALUE_1, OTSIKKO_1), valinta(TAVOITEALUE_1, TAVOITE_1)));
        TaiteenOpintokokonaisuusDto ok = taiteenperusopetusService.addOpintokokonaisuus(ops.getId(), vaiheId, uusi);

        NavigationNodeDto navi = dispatcher.get(ops.getToteutus(), NavigationBuilder.class).buildNavigation(ops.getId());
        List<NavigationNodeDto> taiteenalaNodet = navi.getChildren().stream()
                .filter(n -> n.getType() == NavigationType.taiteenala)
                .collect(Collectors.toList());
        assertThat(taiteenalaNodet).hasSize(1);
        assertThat(navi.getChildren()).extracting(NavigationNodeDto::getType).contains(NavigationType.uusi_taiteenala);

        NavigationNodeDto taiteenalaNode = taiteenalaNodet.get(0);
        assertThat(taiteenalaNode.getId()).isEqualTo(taiteenala.getId());
        assertThat(taiteenalaNode.getChildren()).extracting(NavigationNodeDto::getType)
                .containsExactly(NavigationType.tpo_tekstikappale, NavigationType.taiteenalanvaihe, NavigationType.tpo_tekstikappale,
                        NavigationType.uusi_tpo_tekstikappale);
        assertThat(lapsiTyypilla(taiteenalaNode, NavigationType.uusi_tpo_tekstikappale).getMeta())
                .containsEntry("taiteenalaId", taiteenala.getId());
        NavigationNodeDto tekstikappaleNode = taiteenalaNode.getChildren().get(0);
        assertThat(tekstikappaleNode.getMeta())
                .containsEntry("taiteenalaId", taiteenala.getId())
                .containsEntry("perusteestaPoistettu", false);
        assertThat(tekstikappaleNode.getChildren()).extracting(NavigationNodeDto::getType)
                .containsExactly(NavigationType.tpo_tekstikappale);

        NavigationNodeDto vaiheNode = lapsiTyypilla(taiteenalaNode, NavigationType.taiteenalanvaihe);
        assertThat(vaiheNode.getId()).isEqualTo(vaiheId);
        assertThat(vaiheNode.getChildren()).extracting(NavigationNodeDto::getType)
                .containsExactly(NavigationType.taiteenopintokokonaisuus, NavigationType.uusi_opintokokonaisuus);
        assertThat(vaiheNode.getChildren().get(0).getId()).isEqualTo(ok.getId());
        assertThat(vaiheNode.getChildren().get(0).getMeta()).containsEntry("vaiheId", vaiheId);
        assertThat(vaiheNode.getChildren().get(1).getMeta()).containsEntry("vaiheId", vaiheId);

        OpetussuunnitelmaExportTpoDto export = dispatcher.get(ops.getToteutus(), OpsExport.class)
                .export(ops.getId(), OpetussuunnitelmaExportTpoDto.class);
        SisaltoViiteExportDto exportTaiteenala = export.getTpo().getSisalto().getLapset().get(0);
        assertThat(exportTaiteenala.getTyyppi()).isEqualTo(SisaltoTyyppi.TAITEENALA);
        assertThat(exportTaiteenala.getTaiteenala().getPerusteenTaiteenala().getId()).isEqualTo(MUSIIKKI);
        assertThat(exportTaiteenala.getLapset()).extracting(SisaltoViiteExportDto::getTyyppi)
                .containsExactly(SisaltoTyyppi.TEKSTIKAPPALE, SisaltoTyyppi.TAITEENALAN_VAIHE, SisaltoTyyppi.TEKSTIKAPPALE);

        SisaltoViiteExportDto exportTeksti = exportTaiteenala.getLapset().get(0);
        assertThat(exportTeksti.getPerusteenTekstikappale().getTeksti().get(Kieli.FI))
                .isEqualTo("<p>Musiikin opetuksen toteuttamisen kuvaus</p>");
        assertThat(exportTeksti.getLapset()).hasSize(1);

        SisaltoViiteExportDto exportVaihe = exportTaiteenala.getLapset().get(1);
        assertThat(exportVaihe.getVaihe().getPerusteenVaihe().getTavoitealueet()).hasSize(2);
        TaiteenOpintokokonaisuusExportDto exportOk = exportVaihe.getLapset().get(0).getOpintokokonaisuus();
        assertThat(exportOk.getTavoitealueet()).extracting(PerusteTavoiteAlueDto::getId).containsExactly(TAVOITEALUE_1);
        assertThat(exportOk.getTavoitealueet().get(0).getTavoitteet()).extracting("uri").containsExactly(TAVOITE_1);
    }

    @Test
    public void testVaiheenPiilotus() {
        OpetussuunnitelmaDto ops = createTpoOps(Collections.singletonList(MUSIIKKI));
        Long vaiheId = taiteenperusopetusService.getTaiteenalat(ops.getId()).get(0).getVaiheet().get(0).getId();

        TaiteenalanVaiheDto vaihe = taiteenperusopetusService.getVaihe(ops.getId(), vaiheId);
        assertThat(vaihe.isPiilotettu()).isFalse();
        vaihe.setPiilotettu(true);
        vaihe = taiteenperusopetusService.updateVaihe(ops.getId(), vaiheId, vaihe);
        assertThat(vaihe.isPiilotettu()).isTrue();

        NavigationNodeDto navi = dispatcher.get(ops.getToteutus(), NavigationBuilder.class).buildNavigation(ops.getId());
        NavigationNodeDto vaiheNode = lapsiTyypilla(lapsiTyypilla(navi, NavigationType.taiteenala), NavigationType.taiteenalanvaihe);
        assertThat(vaiheNode.getMeta()).containsEntry("piilotettu", true);

        assertThat(exportLapsi(taiteenperusopetusService.getExportSisalto(ops.getId()), SisaltoTyyppi.TAITEENALAN_VAIHE)).isNull();

        vaihe.setPiilotettu(false);
        taiteenperusopetusService.updateVaihe(ops.getId(), vaiheId, vaihe);
        assertThat(exportLapsi(taiteenperusopetusService.getExportSisalto(ops.getId()), SisaltoTyyppi.TAITEENALAN_VAIHE)).isNotNull();
    }

    private SisaltoViiteExportDto exportLapsi(TpoSisaltoExportDto export, SisaltoTyyppi tyyppi) {
        return export.getSisalto().getLapset().get(0).getLapset().stream()
                .filter(lapsi -> lapsi.getTyyppi() == tyyppi)
                .findFirst()
                .orElse(null);
    }

    private NavigationNodeDto lapsiTyypilla(NavigationNodeDto node, NavigationType tyyppi) {
        return node.getChildren().stream()
                .filter(lapsi -> lapsi.getType() == tyyppi)
                .findFirst()
                .orElseThrow();
    }

    @Test
    public void testOpintokokonaisuudenTekstitJulkaisukielilla() {
        OpetussuunnitelmaDto ops = createTpoOps(createTpoPohja(), Collections.singletonList(MUSIIKKI), new HashSet<>(Arrays.asList(Kieli.FI, Kieli.SV)));
        Long vaiheId = taiteenperusopetusService.getTaiteenalat(ops.getId()).get(0).getVaiheet().get(0).getId();

        TaiteenOpintokokonaisuusDto uusi = new TaiteenOpintokokonaisuusDto();
        uusi.setNimi(lt("Opintokokonaisuus"));
        uusi.setLaajuus(10L);
        uusi.setKuvaus(lt("Kuvaus"));
        Long opintokokonaisuusId = taiteenperusopetusService.addOpintokokonaisuus(ops.getId(), vaiheId, uusi).getId();

        assertThat(opintokokonaisuusVirheet(ops.getId(), opintokokonaisuusId))
                .containsExactlyInAnyOrder("nimi-oltava-kaikilla-julkaisukielilla", "kielisisaltoa-ei-loytynyt-opsin-kielilla");

        TaiteenOpintokokonaisuusDto opintokokonaisuus = taiteenperusopetusService.getOpintokokonaisuus(ops.getId(), opintokokonaisuusId);
        opintokokonaisuus.setNimi(kaksikielinen("Opintokokonaisuus", "Studiehelhet"));
        opintokokonaisuus.setKuvaus(kaksikielinen("Kuvaus", "Beskrivning"));
        opintokokonaisuus.setKeskeisetSisallot(lt("Keskeiset sisällöt"));
        taiteenperusopetusService.updateOpintokokonaisuus(ops.getId(), opintokokonaisuusId, opintokokonaisuus);

        assertThat(opintokokonaisuusVirheet(ops.getId(), opintokokonaisuusId))
                .containsExactly("kielisisaltoa-ei-loytynyt-opsin-kielilla");

        opintokokonaisuus = taiteenperusopetusService.getOpintokokonaisuus(ops.getId(), opintokokonaisuusId);
        opintokokonaisuus.setKeskeisetSisallot(kaksikielinen("Keskeiset sisällöt", "Centralt innehåll"));
        taiteenperusopetusService.updateOpintokokonaisuus(ops.getId(), opintokokonaisuusId, opintokokonaisuus);

        assertThat(opintokokonaisuusVirheet(ops.getId(), opintokokonaisuusId)).isEmpty();
    }

    @Test
    public void testOpintokokonaisuudenTyhjaNimi() {
        OpetussuunnitelmaDto ops = createTpoOps(createTpoPohja(), Collections.singletonList(MUSIIKKI), new HashSet<>(Arrays.asList(Kieli.FI, Kieli.SV)));
        Long vaiheId = taiteenperusopetusService.getTaiteenalat(ops.getId()).get(0).getVaiheet().get(0).getId();

        TaiteenOpintokokonaisuusDto uusi = new TaiteenOpintokokonaisuusDto();
        uusi.setLaajuus(10L);
        Long opintokokonaisuusId = taiteenperusopetusService.addOpintokokonaisuus(ops.getId(), vaiheId, uusi).getId();

        assertThat(opintokokonaisuusVirheet(ops.getId(), opintokokonaisuusId))
                .containsExactly("nimi-oltava-kaikilla-julkaisukielilla");
    }

    @Test
    public void testTaiteenalanPaikallinenTarkennusJulkaisukielilla() {
        OpetussuunnitelmaDto ops = createTpoOps(createTpoPohja(), Collections.singletonList(MUSIIKKI), new HashSet<>(Arrays.asList(Kieli.FI, Kieli.SV)));
        Long taiteenalaId = taiteenperusopetusService.getTaiteenalat(ops.getId()).get(0).getId();

        assertThat(virheet(ops.getId(), NavigationType.taiteenala, taiteenalaId)).isEmpty();

        TaiteenalaDto taiteenala = taiteenperusopetusService.getTaiteenala(ops.getId(), taiteenalaId);
        taiteenala.setPaikallinenTarkennus(lt("Paikallinen musiikki"));
        taiteenperusopetusService.updateTaiteenala(ops.getId(), taiteenalaId, taiteenala);

        assertThat(virheet(ops.getId(), NavigationType.taiteenala, taiteenalaId))
                .containsExactly("kielisisaltoa-ei-loytynyt-opsin-kielilla");

        taiteenala = taiteenperusopetusService.getTaiteenala(ops.getId(), taiteenalaId);
        taiteenala.setPaikallinenTarkennus(kaksikielinen("Paikallinen musiikki", "Lokal musik"));
        taiteenperusopetusService.updateTaiteenala(ops.getId(), taiteenalaId, taiteenala);

        assertThat(virheet(ops.getId(), NavigationType.taiteenala, taiteenalaId)).isEmpty();
    }

    @Test
    public void testVaiheenVapaatTekstitJulkaisukielilla() {
        OpetussuunnitelmaDto ops = createTpoOps(createTpoPohja(), Collections.singletonList(MUSIIKKI), new HashSet<>(Arrays.asList(Kieli.FI, Kieli.SV)));
        Long vaiheId = taiteenperusopetusService.getTaiteenalat(ops.getId()).get(0).getVaiheet().get(0).getId();

        TaiteenalanVaiheDto vaihe = taiteenperusopetusService.getVaihe(ops.getId(), vaiheId);
        vaihe.getVapaatTekstit().get(0).setPaikallinenTarkennus(lt("Vapaan tekstin tarkennus"));
        taiteenperusopetusService.updateVaihe(ops.getId(), vaiheId, vaihe);

        assertThat(virheet(ops.getId(), NavigationType.taiteenalanvaihe, vaiheId))
                .contains("kielisisaltoa-ei-loytynyt-opsin-kielilla");

        vaihe = taiteenperusopetusService.getVaihe(ops.getId(), vaiheId);
        vaihe.setPiilotettu(true);
        taiteenperusopetusService.updateVaihe(ops.getId(), vaiheId, vaihe);

        assertThat(virheet(ops.getId(), NavigationType.taiteenalanvaihe, vaiheId))
                .doesNotContain("kielisisaltoa-ei-loytynyt-opsin-kielilla");

        vaihe = taiteenperusopetusService.getVaihe(ops.getId(), vaiheId);
        vaihe.setPiilotettu(false);
        vaihe.getVapaatTekstit().get(0).setPaikallinenTarkennus(kaksikielinen("Vapaan tekstin tarkennus", "Precisering av fri text"));
        taiteenperusopetusService.updateVaihe(ops.getId(), vaiheId, vaihe);

        assertThat(virheet(ops.getId(), NavigationType.taiteenalanvaihe, vaiheId))
                .doesNotContain("kielisisaltoa-ei-loytynyt-opsin-kielilla");
    }

    @Test
    public void testTpoTekstikappaleJulkaisukielilla() {
        OpetussuunnitelmaDto ops = createTpoOps(createTpoPohja(), Collections.singletonList(MUSIIKKI), new HashSet<>(Arrays.asList(Kieli.FI, Kieli.SV)));
        Long tekstikappaleId = taiteenperusopetusService.getRakenne(ops.getId()).getLapset().get(0).getLapset().get(0).getId();

        assertThat(virheet(ops.getId(), NavigationType.tpo_tekstikappale, tekstikappaleId)).isEmpty();

        TpoTekstikappaleDto tekstikappale = taiteenperusopetusService.getTekstikappale(ops.getId(), tekstikappaleId);
        tekstikappale.getTekstiKappale().setTeksti(lt("Tarkennus"));
        taiteenperusopetusService.updateTekstikappale(ops.getId(), tekstikappaleId, tekstikappale);

        assertThat(virheet(ops.getId(), NavigationType.tpo_tekstikappale, tekstikappaleId))
                .containsExactly("kielisisaltoa-ei-loytynyt-opsin-kielilla");

        tekstikappale = taiteenperusopetusService.getTekstikappale(ops.getId(), tekstikappaleId);
        tekstikappale.setPiilotettu(true);
        taiteenperusopetusService.updateTekstikappale(ops.getId(), tekstikappaleId, tekstikappale);

        assertThat(virheet(ops.getId(), NavigationType.tpo_tekstikappale, tekstikappaleId)).isEmpty();

        tekstikappale = taiteenperusopetusService.getTekstikappale(ops.getId(), tekstikappaleId);
        tekstikappale.setPiilotettu(false);
        tekstikappale.getTekstiKappale().setTeksti(kaksikielinen("Tarkennus", "Precisering"));
        taiteenperusopetusService.updateTekstikappale(ops.getId(), tekstikappaleId, tekstikappale);

        assertThat(virheet(ops.getId(), NavigationType.tpo_tekstikappale, tekstikappaleId)).isEmpty();
    }

    private List<String> opintokokonaisuusVirheet(Long opsId, Long opintokokonaisuusId) {
        return virheet(opsId, NavigationType.taiteenopintokokonaisuus, opintokokonaisuusId);
    }

    private List<String> virheet(Long opsId, NavigationType tyyppi, Long id) {
        return validointiService.validoiOpetussuunnitelma(opsId).stream()
                .flatMap(validointi -> validointi.getVirheet().stream())
                .filter(virhe -> virhe.getNavigationNode() != null
                        && tyyppi.equals(virhe.getNavigationNode().getType())
                        && id.equals(virhe.getNavigationNode().getId()))
                .map(Validointi.Virhe::getKuvaus)
                .collect(Collectors.toList());
    }

    private LokalisoituTekstiDto kaksikielinen(String fi, String sv) {
        Map<Kieli, String> tekstit = new HashMap<>();
        tekstit.put(Kieli.FI, fi);
        tekstit.put(Kieli.SV, sv);
        return new LokalisoituTekstiDto(null, tekstit);
    }

    private TavoitealueValintaDto valinta(Long tavoitealueId, String koodiUri) {
        return new TavoitealueValintaDto(tavoitealueId, koodiUri);
    }

    private OpetussuunnitelmaDto createTpoOps(List<Long> taiteenalat) {
        return createTpoOps(createTpoPohja(), taiteenalat);
    }

    private OpetussuunnitelmaDto createTpoPohja() {
        OpetussuunnitelmaLuontiDto pohjaLuonti = new OpetussuunnitelmaLuontiDto();
        pohjaLuonti.setNimi(lt(uniikkiString()));
        pohjaLuonti.setKuvaus(lt(uniikkiString()));
        pohjaLuonti.setTila(Tila.LUONNOS);
        pohjaLuonti.setTyyppi(Tyyppi.POHJA);
        pohjaLuonti.setKoulutustyyppi(KoulutusTyyppi.TPO);
        pohjaLuonti.setPerusteenDiaarinumero("tpo-diaarinumero");
        pohjaLuonti.setKunnat(new HashSet<>(Collections.singleton(kunta())));
        pohjaLuonti.setOrganisaatiot(new HashSet<>(Collections.singleton(koulu())));

        OpetussuunnitelmaDto pohja = opetussuunnitelmaService.addPohja(pohjaLuonti);
        opetussuunnitelmaService.updateTila(pohja.getId(), Tila.VALMIS);
        return pohja;
    }

    private OpetussuunnitelmaDto createTpoOps(OpetussuunnitelmaDto pohja, List<Long> taiteenalat) {
        return createTpoOps(pohja, taiteenalat, null);
    }

    private OpetussuunnitelmaDto createTpoOps(OpetussuunnitelmaDto pohja, List<Long> taiteenalat, Set<Kieli> julkaisukielet) {
        OpetussuunnitelmaLuontiDto opsLuonti = new OpetussuunnitelmaLuontiDto();
        opsLuonti.setJulkaisukielet(julkaisukielet);
        opsLuonti.setNimi(lt(uniikkiString()));
        opsLuonti.setKuvaus(lt(uniikkiString()));
        opsLuonti.setTila(Tila.LUONNOS);
        opsLuonti.setTyyppi(Tyyppi.OPS);
        opsLuonti.setKoulutustyyppi(KoulutusTyyppi.TPO);
        opsLuonti.setEsikatseltavissa(true);
        opsLuonti.setKunnat(new HashSet<>(Collections.singleton(kunta())));
        opsLuonti.setOrganisaatiot(new HashSet<>(Collections.singleton(koulu())));
        opsLuonti.setPohja(Reference.of(pohja.getId()));
        opsLuonti.setTaiteenalat(taiteenalat);
        return opetussuunnitelmaService.addOpetussuunnitelma(opsLuonti);
    }

    private KoodistoDto kunta() {
        KoodistoDto kunta = new KoodistoDto();
        kunta.setKoodiUri("kunta_837");
        return kunta;
    }

    private OrganisaatioDto koulu() {
        OrganisaatioDto kouluDto = new OrganisaatioDto();
        kouluDto.setNimi(lt("Etelä-Hervannan koulu"));
        kouluDto.setOid("1.2.246.562.10.00000000001");
        return kouluDto;
    }
}
