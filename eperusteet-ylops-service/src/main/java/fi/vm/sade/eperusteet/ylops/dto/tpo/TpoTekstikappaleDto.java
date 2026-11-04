package fi.vm.sade.eperusteet.ylops.dto.tpo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import fi.vm.sade.eperusteet.ylops.dto.teksti.TekstiKappaleDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * Taiteenalan alla oleva perusteen tekstikappaleen paikallinen tarkennus.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class TpoTekstikappaleDto {
    private Long id;
    private boolean piilotettu;
    private boolean naytaPerusteenTeksti;
    private TekstiKappaleDto tekstiKappale;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long perusteenOsaId;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Long taiteenalaId;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private TekstiKappaleDto perusteenTekstikappale;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private boolean perusteestaPoistettu;

    /**
     * Pohjaopetussuunnitelman (ja sen pohjan) tekstit.
     */
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private List<TekstiKappaleDto> alkuperaiset = new ArrayList<>();
}
