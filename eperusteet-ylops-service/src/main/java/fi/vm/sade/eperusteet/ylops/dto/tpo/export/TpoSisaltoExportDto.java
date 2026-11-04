package fi.vm.sade.eperusteet.ylops.dto.tpo.export;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import fi.vm.sade.eperusteet.ylops.dto.sisalto.SisaltoViiteExportDto;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class TpoSisaltoExportDto {
    /**
     * Taiteenalarakenteen juuri. Juuren lapset ovat taiteenaloja.
     */
    private SisaltoViiteExportDto sisalto;
}
