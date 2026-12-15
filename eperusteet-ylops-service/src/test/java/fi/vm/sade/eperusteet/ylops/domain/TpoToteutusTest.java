package fi.vm.sade.eperusteet.ylops.domain;

import fi.vm.sade.eperusteet.ylops.domain.ops.Opetussuunnitelma;
import fi.vm.sade.eperusteet.ylops.dto.peruste.PerusteDto;
import fi.vm.sade.eperusteet.ylops.dto.peruste.TPOOpetuksenSisaltoDto;
import fi.vm.sade.eperusteet.ylops.dto.peruste.tpo.TpoPerusteenTaiteenalaDto;
import fi.vm.sade.eperusteet.ylops.dto.peruste.tpo.TpoSisaltoViiteDto;
import fi.vm.sade.eperusteet.ylops.service.external.impl.perustedto.TekstiKappaleDto;
import fi.vm.sade.eperusteet.ylops.service.external.impl.perustedto.TekstiKappaleViiteDto;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

public class TpoToteutusTest {

    @Test
    public void vanhaTpoOpsOnYksinkertainen() {
        assertThat(tpoOps(null).getToteutus()).isEqualTo(KoulutustyyppiToteutus.YKSINKERTAINEN);
        assertThat(tpoOps(KoulutustyyppiToteutus.TPO).getToteutus()).isEqualTo(KoulutustyyppiToteutus.YKSINKERTAINEN);
        assertThat(tpoOps(KoulutustyyppiToteutus.YKSINKERTAINEN).getToteutus()).isEqualTo(KoulutustyyppiToteutus.YKSINKERTAINEN);
    }

    @Test
    public void tpo2026OpsOnTpo2026() {
        assertThat(tpoOps(KoulutustyyppiToteutus.TPO2026).getToteutus()).isEqualTo(KoulutustyyppiToteutus.TPO2026);
    }

    @Test
    public void vanhanTpoPerusteenTekstipuussaOvatTaiteenalat() {
        TekstiKappaleViiteDto puu = tpoPeruste(KoulutustyyppiToteutus.TPO).getTekstiKappaleViiteSisalto();

        assertThat(puu.getLapset().stream().map(TekstiKappaleViiteDto::getId).collect(Collectors.toList()))
                .containsExactly(2L, 3L);
        assertThat(puu.getLapset().get(1).getTekstiKappale().getId()).isEqualTo(30L);
    }

    @Test
    public void tpo2026PerusteenTekstipuussaEiOleTaiteenaloja() {
        TekstiKappaleViiteDto puu = tpoPeruste(KoulutustyyppiToteutus.TPO2026).getTekstiKappaleViiteSisalto();

        assertThat(puu.getLapset().stream().map(TekstiKappaleViiteDto::getId).collect(Collectors.toList()))
                .containsExactly(2L);
    }

    private Opetussuunnitelma tpoOps(KoulutustyyppiToteutus toteutus) {
        Opetussuunnitelma ops = new Opetussuunnitelma();
        ops.setKoulutustyyppi(KoulutusTyyppi.TPO);
        ops.setToteutus(toteutus);
        return ops;
    }

    private PerusteDto tpoPeruste(KoulutustyyppiToteutus toteutus) {
        TekstiKappaleDto tekstikappale = new TekstiKappaleDto();
        tekstikappale.setId(20L);
        tekstikappale.setOsanTyyppi("tekstikappale");

        TpoPerusteenTaiteenalaDto taiteenala = new TpoPerusteenTaiteenalaDto();
        taiteenala.setId(30L);
        taiteenala.setOsanTyyppi("taiteenala");

        TpoSisaltoViiteDto juuri = new TpoSisaltoViiteDto(1L, null, new ArrayList<>(Arrays.asList(
                new TpoSisaltoViiteDto(2L, tekstikappale, new ArrayList<>()),
                new TpoSisaltoViiteDto(3L, taiteenala, new ArrayList<>()))));

        PerusteDto peruste = new PerusteDto();
        peruste.setToteutus(toteutus);
        peruste.setTpo(new TPOOpetuksenSisaltoDto(juuri));
        return peruste;
    }
}
