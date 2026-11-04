package fi.vm.sade.eperusteet.ylops.domain.sisalto;

import fi.vm.sade.eperusteet.ylops.dto.navigation.NavigationType;

/**
 * SisaltoViite-puun solmun tyyppi.
 */
public enum SisaltoTyyppi {
    JUURI(NavigationType.root),
    TAITEENALA(NavigationType.taiteenala),
    TAITEENALAN_VAIHE(NavigationType.taiteenalanvaihe),
    TEKSTIKAPPALE(NavigationType.tpo_tekstikappale),
    TAITEEN_OPINTOKOKONAISUUS(NavigationType.taiteenopintokokonaisuus);

    private final NavigationType navigationType;

    SisaltoTyyppi(NavigationType navigationType) {
        this.navigationType = navigationType;
    }

    public NavigationType getNavigationType() {
        return navigationType;
    }
}
