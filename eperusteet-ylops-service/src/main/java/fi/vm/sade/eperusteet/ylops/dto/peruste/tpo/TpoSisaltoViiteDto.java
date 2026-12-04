package fi.vm.sade.eperusteet.ylops.dto.peruste.tpo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import fi.vm.sade.eperusteet.ylops.service.external.impl.perustedto.PerusteenOsaDto;
import fi.vm.sade.eperusteet.ylops.service.external.impl.perustedto.TekstiKappaleDto;
import fi.vm.sade.eperusteet.ylops.service.external.impl.perustedto.TekstiKappaleViiteDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class TpoSisaltoViiteDto {
    private Long id;
    private PerusteenOsaDto.Laaja perusteenOsa;
    private List<TpoSisaltoViiteDto> lapset = new ArrayList<>();

    @JsonIgnore
    public List<TpoPerusteenTaiteenalaDto> getTaiteenalat() {
        return flatten()
                .filter(viite -> viite.getPerusteenOsa() instanceof TpoPerusteenTaiteenalaDto)
                .map(viite -> {
                    TpoPerusteenTaiteenalaDto taiteenala = (TpoPerusteenTaiteenalaDto) viite.getPerusteenOsa();
                    taiteenala.setVaiheet(viite.getLapset().stream()
                            .map(TpoSisaltoViiteDto::getPerusteenOsa)
                            .filter(TpoPerusteenTaiteenalaVaiheDto.class::isInstance)
                            .map(TpoPerusteenTaiteenalaVaiheDto.class::cast)
                            .collect(Collectors.toList()));
                    taiteenala.setLapset(viite.getLapset());
                    return taiteenala;
                })
                .collect(Collectors.toList());
    }

    @JsonIgnore
    public TekstiKappaleViiteDto getTekstiKappaleViiteSisalto() {
        List<TekstiKappaleViiteDto> tekstiLapset = lapset.stream()
                .filter(lapsi -> !(lapsi.getPerusteenOsa() instanceof TpoPerusteenTaiteenalaDto)
                        && !(lapsi.getPerusteenOsa() instanceof TpoPerusteenTaiteenalaVaiheDto))
                .map(lapsi -> lapsi.getTekstiKappaleViiteSisalto())
                .collect(Collectors.toList());
        TekstiKappaleDto tekstiKappale = perusteenOsa instanceof TekstiKappaleDto ? (TekstiKappaleDto) perusteenOsa : null;
        return new TekstiKappaleViiteDto(id, tekstiKappale, tekstiLapset);
    }

    @JsonIgnore
    public TekstiKappaleViiteDto getKaikkiTekstiKappaleViitteina() {
        List<TekstiKappaleViiteDto> tekstiLapset = lapset.stream()
                .map(TpoSisaltoViiteDto::getKaikkiTekstiKappaleViitteina)
                .collect(Collectors.toList());
        return new TekstiKappaleViiteDto(id, tekstiKappaleena(perusteenOsa), tekstiLapset);
    }

    private static TekstiKappaleDto tekstiKappaleena(PerusteenOsaDto.Laaja osa) {
        if (osa == null || osa instanceof TekstiKappaleDto) {
            return (TekstiKappaleDto) osa;
        }
        TekstiKappaleDto kappale = new TekstiKappaleDto();
        kappale.setId(osa.getId());
        kappale.setLuotu(osa.getLuotu());
        kappale.setMuokattu(osa.getMuokattu());
        kappale.setMuokkaaja(osa.getMuokkaaja());
        kappale.setMuokkaajanNimi(osa.getMuokkaajanNimi());
        kappale.setNimi(osa.getNimi());
        kappale.setTila(osa.getTila());
        kappale.setTunniste(osa.getTunniste());
        kappale.setKoodi(osa.getKoodi());
        kappale.setOsanTyyppi(osa.getOsanTyyppi());
        if (osa instanceof TpoPerusteenTaiteenalaDto) {
            kappale.setTeksti(((TpoPerusteenTaiteenalaDto) osa).getTeksti());
        } else if (osa instanceof TpoPerusteenTaiteenalaVaiheDto) {
            kappale.setTeksti(((TpoPerusteenTaiteenalaVaiheDto) osa).getKuvaus());
        }
        return kappale;
    }

    private Stream<TpoSisaltoViiteDto> flatten() {
        return Stream.concat(Stream.of(this), lapset.stream().flatMap(TpoSisaltoViiteDto::flatten));
    }
}
