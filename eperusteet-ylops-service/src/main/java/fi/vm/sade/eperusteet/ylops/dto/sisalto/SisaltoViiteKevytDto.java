package fi.vm.sade.eperusteet.ylops.dto.sisalto;

import fi.vm.sade.eperusteet.ylops.domain.sisalto.SisaltoTyyppi;
import fi.vm.sade.eperusteet.ylops.dto.teksti.LokalisoituTekstiDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * SisaltoViite-puun rakenne navigaatiota varten.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SisaltoViiteKevytDto {
    private Long id;
    private SisaltoTyyppi tyyppi;
    private Long perusteenOsaId;
    private LokalisoituTekstiDto nimi;
    private boolean piilotettu;
    private boolean perusteestaPoistettu;
    private List<SisaltoViiteKevytDto> lapset = new ArrayList<>();
}
