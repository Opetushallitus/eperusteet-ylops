package fi.vm.sade.eperusteet.ylops.service.ops.impl;

import com.google.common.collect.Sets;
import fi.vm.sade.eperusteet.ylops.domain.KoulutustyyppiToteutus;
import fi.vm.sade.eperusteet.ylops.dto.OpetussuunnitelmaExportDto;
import fi.vm.sade.eperusteet.ylops.dto.export.OpetussuunnitelmaExportTpoDto;
import fi.vm.sade.eperusteet.ylops.dto.koodisto.OrganisaatioTyyppi;
import fi.vm.sade.eperusteet.ylops.service.mapping.DtoMapper;
import fi.vm.sade.eperusteet.ylops.service.ops.OpsDispatcher;
import fi.vm.sade.eperusteet.ylops.service.ops.OpsExport;
import fi.vm.sade.eperusteet.ylops.service.tpo.TaiteenperusopetusService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Component
@Transactional
public class OpsExportTaiteenperusopetusImpl implements OpsExport {

    @Autowired
    private OpsDispatcher dispatcher;

    @Autowired
    private TaiteenperusopetusService taiteenperusopetusService;

    @Autowired
    private DtoMapper mapper;

    @Override
    public <T extends OpetussuunnitelmaExportDto> T export(Long opsId, Class<T> clz) {
        OpetussuunnitelmaExportDto base = dispatcher
                .get(KoulutustyyppiToteutus.YKSINKERTAINEN, OpsExport.class)
                .export(opsId, OpetussuunnitelmaExportDto.class);
        OpetussuunnitelmaExportTpoDto result = mapper.map(base, OpetussuunnitelmaExportTpoDto.class);
        result.setTpo(taiteenperusopetusService.getExportSisalto(opsId));
        if (isOppilaitoksenOpetussuunnitelma(result)) {
            result.setKunnat(new HashSet<>());
        }
        return clz.cast(result);
    }

    private boolean isOppilaitoksenOpetussuunnitelma(OpetussuunnitelmaExportDto ops) {
        return ops.getKoulutuksenjarjestaja() != null
                && ops.getKoulutuksenjarjestaja().getTyypit() != null
                && ops.getKoulutuksenjarjestaja().getTyypit().contains(OrganisaatioTyyppi.OPPILAITOS);
    }

    @Override
    public Set<KoulutustyyppiToteutus> getTyypit() {
        return Sets.newHashSet(KoulutustyyppiToteutus.TPO2026);
    }

    @Override
    public Class<? extends OpetussuunnitelmaExportDto> getExportClass() {
        return OpetussuunnitelmaExportTpoDto.class;
    }
}
