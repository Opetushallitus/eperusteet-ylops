package fi.vm.sade.eperusteet.ylops.service.ops.impl.navigationpublic;

import com.google.common.collect.Sets;
import fi.vm.sade.eperusteet.ylops.domain.KoulutustyyppiToteutus;
import fi.vm.sade.eperusteet.ylops.dto.export.OpetussuunnitelmaExportTpoDto;
import fi.vm.sade.eperusteet.ylops.dto.navigation.NavigationNodeDto;
import fi.vm.sade.eperusteet.ylops.dto.navigation.NavigationType;
import fi.vm.sade.eperusteet.ylops.domain.sisalto.SisaltoTyyppi;
import fi.vm.sade.eperusteet.ylops.dto.sisalto.SisaltoViiteExportDto;
import fi.vm.sade.eperusteet.ylops.dto.teksti.LokalisoituTekstiDto;
import fi.vm.sade.eperusteet.ylops.dto.tpo.export.TpoSisaltoExportDto;
import fi.vm.sade.eperusteet.ylops.service.ops.NavigationBuilderPublic;
import fi.vm.sade.eperusteet.ylops.service.ops.OpetussuunnitelmaService;
import fi.vm.sade.eperusteet.ylops.service.ops.OpsDispatcher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@Transactional
public class NavigationBuilderTaiteenperusopetusPublicImpl implements NavigationBuilderPublic {

    @Autowired
    private OpsDispatcher dispatcher;

    @Autowired
    private OpetussuunnitelmaService opetussuunnitelmaService;

    @Override
    public Set<KoulutustyyppiToteutus> getTyypit() {
        return Sets.newHashSet(KoulutustyyppiToteutus.TPO2026);
    }

    @Override
    public NavigationNodeDto buildNavigation(Long opsId, Integer revision) {
        OpetussuunnitelmaExportTpoDto export = (OpetussuunnitelmaExportTpoDto) opetussuunnitelmaService
                .getOpetussuunnitelmaJulkaistuSisalto(opsId, revision);
        TpoSisaltoExportDto sisalto = export.getTpo() != null ? export.getTpo() : new TpoSisaltoExportDto();

        return dispatcher.get(NavigationBuilderPublic.class).buildNavigation(opsId, revision)
                .addAll(sisalto.getSisalto() != null
                        ? sisalto.getSisalto().getLapset().stream()
                                .map(lapsi -> mapSolmu(lapsi, null, null))
                                .collect(Collectors.toList())
                        : List.of());
    }

    private NavigationNodeDto mapSolmu(SisaltoViiteExportDto solmu, Long taiteenalaId, Long vaiheId) {
        NavigationNodeDto node = NavigationNodeDto.of(solmu.getTyyppi().getNavigationType(), nimi(solmu), solmu.getId());

        Long lastenTaiteenalaId = taiteenalaId;
        Long lastenVaiheId = vaiheId;
        if (solmu.getTyyppi() == SisaltoTyyppi.TAITEENALA) {
            lastenTaiteenalaId = solmu.getId();
        } else {
            node.meta("taiteenalaId", taiteenalaId);
        }
        if (solmu.getTyyppi() == SisaltoTyyppi.TAITEENALAN_VAIHE) {
            lastenVaiheId = solmu.getId();
        }
        if (solmu.getTyyppi() == SisaltoTyyppi.TAITEEN_OPINTOKOKONAISUUS) {
            node.meta("vaiheId", vaiheId);
        }

        for (SisaltoViiteExportDto lapsi : solmu.getLapset()) {
            node.add(mapSolmu(lapsi, lastenTaiteenalaId, lastenVaiheId));
        }
        return node;
    }

    private LokalisoituTekstiDto nimi(SisaltoViiteExportDto solmu) {
        if (solmu.getTaiteenala() != null) {
            return solmu.getTaiteenala().getNimi();
        }
        if (solmu.getVaihe() != null) {
            return solmu.getVaihe().getNimi();
        }
        if (solmu.getOpintokokonaisuus() != null) {
            return solmu.getOpintokokonaisuus().getNimi();
        }
        if (solmu.getPerusteenTekstikappale() != null) {
            return solmu.getPerusteenTekstikappale().getNimi();
        }
        return solmu.getTekstiKappale() != null ? solmu.getTekstiKappale().getNimi() : null;
    }
}
