package fi.vm.sade.eperusteet.ylops.service.ops.impl.navigation;

import com.google.common.collect.Sets;
import fi.vm.sade.eperusteet.ylops.domain.KoulutustyyppiToteutus;
import fi.vm.sade.eperusteet.ylops.domain.sisalto.SisaltoTyyppi;
import fi.vm.sade.eperusteet.ylops.dto.navigation.NavigationNodeDto;
import fi.vm.sade.eperusteet.ylops.dto.navigation.NavigationType;
import fi.vm.sade.eperusteet.ylops.dto.peruste.tpo.TpoPerusteenTaiteenalaDto;
import fi.vm.sade.eperusteet.ylops.dto.sisalto.SisaltoViiteKevytDto;
import fi.vm.sade.eperusteet.ylops.service.ops.NavigationBuilder;
import fi.vm.sade.eperusteet.ylops.service.ops.OpsDispatcher;
import fi.vm.sade.eperusteet.ylops.service.tpo.TaiteenperusopetusService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@Transactional
public class NavigationBuilderTaiteenperusopetusImpl implements NavigationBuilder {

    @Autowired
    private OpsDispatcher dispatcher;

    @Autowired
    private TaiteenperusopetusService taiteenperusopetusService;

    @Override
    public Set<KoulutustyyppiToteutus> getTyypit() {
        return Sets.newHashSet(KoulutustyyppiToteutus.TPO2026);
    }

    @Override
    public NavigationNodeDto buildNavigation(Long opsId) {
        return NavigationNodeDto.of(NavigationType.root)
                .addAll(dispatcher.get(NavigationBuilder.class).buildNavigation(opsId).getChildren())
                .addAll(taiteenalat(opsId));
    }

    private List<NavigationNodeDto> taiteenalat(Long opsId) {
        SisaltoViiteKevytDto rakenne = taiteenperusopetusService.getRakenne(opsId);
        List<NavigationNodeDto> nodes = rakenne.getLapset().stream()
                .map(lapsi -> mapSolmu(lapsi, null, null))
                .collect(Collectors.toList());

        Set<Long> lisatyt = rakenne.getLapset().stream()
                .map(SisaltoViiteKevytDto::getPerusteenOsaId)
                .collect(Collectors.toSet());
        boolean lisattavia = taiteenperusopetusService.getPerusteTaiteenalat(opsId).stream()
                .map(TpoPerusteenTaiteenalaDto::getId)
                .anyMatch(id -> !lisatyt.contains(id));
        if (lisattavia) {
            nodes.add(NavigationNodeDto.of(NavigationType.uusi_taiteenala)
                    .meta("navigation-sub-type", "add"));
        }
        return nodes;
    }

    private NavigationNodeDto mapSolmu(SisaltoViiteKevytDto solmu, Long taiteenalaId, Long vaiheId) {
        NavigationNodeDto node = NavigationNodeDto.of(solmu.getTyyppi().getNavigationType(), solmu.getNimi(), solmu.getId())
                .meta("piilotettu", solmu.isPiilotettu());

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
        if (solmu.getTyyppi() == SisaltoTyyppi.TEKSTIKAPPALE || solmu.getTyyppi() == SisaltoTyyppi.TAITEENALAN_VAIHE) {
            node.meta("perusteestaPoistettu", solmu.isPerusteestaPoistettu());
        }

        for (SisaltoViiteKevytDto lapsi : solmu.getLapset()) {
            node.add(mapSolmu(lapsi, lastenTaiteenalaId, lastenVaiheId));
        }

        if (solmu.getTyyppi() == SisaltoTyyppi.TAITEENALAN_VAIHE) {
            node.add(NavigationNodeDto.of(NavigationType.uusi_opintokokonaisuus)
                    .meta("navigation-sub-type", "add")
                    .meta("taiteenalaId", taiteenalaId)
                    .meta("vaiheId", solmu.getId()));
        }
        if (solmu.getTyyppi() == SisaltoTyyppi.TAITEENALA) {
            node.add(NavigationNodeDto.of(NavigationType.uusi_tpo_tekstikappale)
                    .meta("navigation-sub-type", "add")
                    .meta("taiteenalaId", solmu.getId()));
        }
        return node;
    }
}
