package fi.vm.sade.eperusteet.ylops.dto.sisalto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import fi.vm.sade.eperusteet.ylops.domain.sisalto.SisaltoTyyppi;
import fi.vm.sade.eperusteet.ylops.dto.teksti.TekstiKappaleDto;
import fi.vm.sade.eperusteet.ylops.dto.tpo.export.TaiteenOpintokokonaisuusExportDto;
import fi.vm.sade.eperusteet.ylops.dto.tpo.export.TaiteenalaExportDto;
import fi.vm.sade.eperusteet.ylops.dto.tpo.export.TaiteenalanVaiheExportDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * Julkaisun SisaltoViite-puu. Solmulla on tyypin mukainen sisältö.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SisaltoViiteExportDto {
    private Long id;
    private SisaltoTyyppi tyyppi;
    private Long perusteenOsaId;
    private boolean piilotettu;
    private boolean naytaPerusteenTeksti;

    private TaiteenalaExportDto taiteenala;
    private TaiteenalanVaiheExportDto vaihe;
    private TaiteenOpintokokonaisuusExportDto opintokokonaisuus;

    private TekstiKappaleDto tekstiKappale;
    private TekstiKappaleDto perusteenTekstikappale;
    private List<TekstiKappaleDto> alkuperaiset;

    private List<SisaltoViiteExportDto> lapset = new ArrayList<>();
}
