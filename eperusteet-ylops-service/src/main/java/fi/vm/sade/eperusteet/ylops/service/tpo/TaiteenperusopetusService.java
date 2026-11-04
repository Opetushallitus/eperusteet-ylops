package fi.vm.sade.eperusteet.ylops.service.tpo;

import fi.vm.sade.eperusteet.ylops.dto.RevisionKayttajaDto;
import fi.vm.sade.eperusteet.ylops.dto.peruste.tpo.TpoPerusteenTaiteenalaDto;
import fi.vm.sade.eperusteet.ylops.dto.peruste.tpo.TpoPerusteenTaiteenalaVaiheDto;
import fi.vm.sade.eperusteet.ylops.dto.sisalto.SisaltoViiteKevytDto;
import fi.vm.sade.eperusteet.ylops.dto.teksti.TekstiKappaleDto;
import fi.vm.sade.eperusteet.ylops.dto.tpo.TaiteenOpintokokonaisuusDto;
import fi.vm.sade.eperusteet.ylops.dto.tpo.TaiteenalaDto;
import fi.vm.sade.eperusteet.ylops.dto.tpo.TaiteenalaKevytDto;
import fi.vm.sade.eperusteet.ylops.dto.tpo.TaiteenalanVaiheDto;
import fi.vm.sade.eperusteet.ylops.dto.tpo.TpoTekstikappaleDto;
import fi.vm.sade.eperusteet.ylops.dto.tpo.export.TpoSisaltoExportDto;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.parameters.P;

import java.util.List;

/**
 * Taiteen perusopetuksen taiteenalarakenne. Taiteenalat, vaiheet, opintokokonaisuudet ja taiteenalojen
 * tekstikappaleet ovat SisaltoViite-puun solmuja, ja niitä osoitetaan solmun id:llä.
 */
public interface TaiteenperusopetusService {

    @PreAuthorize("hasPermission(#opsId, 'opetussuunnitelma', 'LUKU')")
    List<TpoPerusteenTaiteenalaDto> getPerusteTaiteenalat(@P("opsId") Long opsId);

    @PreAuthorize("hasPermission(#opsId, 'opetussuunnitelma', 'LUKU')")
    TpoPerusteenTaiteenalaDto getPerusteTaiteenala(@P("opsId") Long opsId, Long perusteenTaiteenalaId);

    @PreAuthorize("hasPermission(#opsId, 'opetussuunnitelma', 'LUKU')")
    TpoPerusteenTaiteenalaVaiheDto getPerusteVaihe(@P("opsId") Long opsId, Long perusteenVaiheId);

    /**
     * Taiteenalarakenne navigaatiota varten. Synkronoi taiteenaloihin perusteeseen lisätyt tekstikappaleet ja vaiheet.
     */
    @PreAuthorize("hasPermission(#opsId, 'opetussuunnitelma', 'LUKU')")
    SisaltoViiteKevytDto getRakenne(@P("opsId") Long opsId);

    @PreAuthorize("hasPermission(#opsId, 'opetussuunnitelma', 'LUKU')")
    List<TaiteenalaKevytDto> getTaiteenalat(@P("opsId") Long opsId);

    @PreAuthorize("hasPermission(#opsId, 'opetussuunnitelma', 'MUOKKAUS')")
    List<TaiteenalaKevytDto> addTaiteenalat(@P("opsId") Long opsId, List<Long> perusteenTaiteenalaIdt);

    /**
     * Kopioi pohjan taiteenalat alipuineen opetussuunnitelmaan.
     *
     * @return kopioitujen taiteenalojen perusteen taiteenala-id:t
     */
    @PreAuthorize("hasPermission(#opsId, 'opetussuunnitelma', 'MUOKKAUS')")
    List<Long> kopioiTaiteenalat(@P("opsId") Long opsId, Long pohjaId, List<Long> perusteenTaiteenalaIdt);

    @PreAuthorize("hasPermission(#opsId, 'opetussuunnitelma', 'LUKU')")
    TaiteenalaDto getTaiteenala(@P("opsId") Long opsId, Long taiteenalaId);

    @PreAuthorize("hasPermission(#opsId, 'opetussuunnitelma', 'MUOKKAUS')")
    TaiteenalaDto updateTaiteenala(@P("opsId") Long opsId, Long taiteenalaId, TaiteenalaDto dto);

    @PreAuthorize("hasPermission(#opsId, 'opetussuunnitelma', 'MUOKKAUS')")
    void removeTaiteenala(@P("opsId") Long opsId, Long taiteenalaId);

    @PreAuthorize("hasPermission(#opsId, 'opetussuunnitelma', 'LUKU')")
    TaiteenalanVaiheDto getVaihe(@P("opsId") Long opsId, Long vaiheId);

    @PreAuthorize("hasPermission(#opsId, 'opetussuunnitelma', 'MUOKKAUS')")
    TaiteenalanVaiheDto updateVaihe(@P("opsId") Long opsId, Long vaiheId, TaiteenalanVaiheDto dto);

    @PreAuthorize("hasPermission(#opsId, 'opetussuunnitelma', 'MUOKKAUS')")
    void removeVaihe(@P("opsId") Long opsId, Long vaiheId);

    @PreAuthorize("hasPermission(#opsId, 'opetussuunnitelma', 'MUOKKAUS')")
    TaiteenOpintokokonaisuusDto addOpintokokonaisuus(@P("opsId") Long opsId, Long vaiheId, TaiteenOpintokokonaisuusDto dto);

    @PreAuthorize("hasPermission(#opsId, 'opetussuunnitelma', 'LUKU')")
    TaiteenOpintokokonaisuusDto getOpintokokonaisuus(@P("opsId") Long opsId, Long opintokokonaisuusId);

    @PreAuthorize("hasPermission(#opsId, 'opetussuunnitelma', 'MUOKKAUS')")
    TaiteenOpintokokonaisuusDto updateOpintokokonaisuus(@P("opsId") Long opsId, Long opintokokonaisuusId, TaiteenOpintokokonaisuusDto dto);

    @PreAuthorize("hasPermission(#opsId, 'opetussuunnitelma', 'MUOKKAUS')")
    void removeOpintokokonaisuus(@P("opsId") Long opsId, Long opintokokonaisuusId);

    @PreAuthorize("hasPermission(#opsId, 'opetussuunnitelma', 'LUKU')")
    TpoTekstikappaleDto getTekstikappale(@P("opsId") Long opsId, Long tekstikappaleId);

    @PreAuthorize("hasPermission(#opsId, 'opetussuunnitelma', 'MUOKKAUS')")
    TpoTekstikappaleDto updateTekstikappale(@P("opsId") Long opsId, Long tekstikappaleId, TpoTekstikappaleDto dto);

    /**
     * Poistaa perusteesta poistetun tekstikappaleen. Perusteessa olevia tekstikappaleita ei voi poistaa.
     */
    @PreAuthorize("hasPermission(#opsId, 'opetussuunnitelma', 'MUOKKAUS')")
    void removeTekstikappale(@P("opsId") Long opsId, Long tekstikappaleId);

    @PreAuthorize("hasPermission(#opsId, 'opetussuunnitelma', 'LUKU')")
    List<RevisionKayttajaDto> getTekstikappaleVersiot(@P("opsId") Long opsId, Long tekstikappaleId);

    @PreAuthorize("hasPermission(#opsId, 'opetussuunnitelma', 'LUKU')")
    TekstiKappaleDto getTekstikappaleVersio(@P("opsId") Long opsId, Long tekstikappaleId, Integer versio);

    @PreAuthorize("hasPermission(#opsId, 'opetussuunnitelma', 'MUOKKAUS')")
    TpoTekstikappaleDto palautaTekstikappaleVersio(@P("opsId") Long opsId, Long tekstikappaleId, Integer versio);

    @PreAuthorize("hasPermission(#opsId, 'opetussuunnitelma', 'LUKU')")
    TpoSisaltoExportDto getExportSisalto(@P("opsId") Long opsId);
}
