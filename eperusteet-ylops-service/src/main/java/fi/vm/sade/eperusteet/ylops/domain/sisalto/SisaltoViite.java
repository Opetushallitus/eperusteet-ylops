package fi.vm.sade.eperusteet.ylops.domain.sisalto;

import fi.vm.sade.eperusteet.ylops.domain.AbstractAuditedReferenceableEntity;
import fi.vm.sade.eperusteet.ylops.domain.HistoriaTapahtuma;
import fi.vm.sade.eperusteet.ylops.domain.ops.Opetussuunnitelma;
import fi.vm.sade.eperusteet.ylops.domain.teksti.LokalisoituTeksti;
import fi.vm.sade.eperusteet.ylops.domain.teksti.TekstiKappale;
import fi.vm.sade.eperusteet.ylops.domain.tpo.TaiteenOpintokokonaisuus;
import fi.vm.sade.eperusteet.ylops.domain.tpo.Taiteenala;
import fi.vm.sade.eperusteet.ylops.domain.tpo.TaiteenalanVaihe;
import fi.vm.sade.eperusteet.ylops.dto.navigation.NavigationType;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.AuditMappedBy;
import org.hibernate.envers.Audited;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * Opetussuunnitelman sisältörakenteen solmu (vrt. eperusteet-amosaa SisaltoViite). Solmulla on tyyppi, viittaus
 * perusteen osaan sekä tyypin mukainen sisältö. Lasten järjestys ja vanhempi tallennetaan vanhemman lapset-listan kautta.
 */
@Entity
@Audited
@Table(name = "sisaltoviite")
public class SisaltoViite extends AbstractAuditedReferenceableEntity implements HistoriaTapahtuma {

    @Getter
    @Setter
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private Opetussuunnitelma owner;

    @Getter
    @Setter
    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SisaltoTyyppi tyyppi;

    @Getter
    @Setter
    @Column(name = "perusteen_osa_id")
    private Long perusteenOsaId;

    @Getter
    @Setter
    private boolean pakollinen;

    @Getter
    @Setter
    private boolean piilotettu;

    @Getter
    @Setter
    @Column(name = "nayta_perusteen_teksti")
    private boolean naytaPerusteenTeksti = true;

    @Getter
    @ManyToOne
    @JoinColumn(name = "vanhempi_id", insertable = false, updatable = false)
    private SisaltoViite vanhempi;

    @Getter
    @Column(name = "lapset_order", insertable = false, updatable = false)
    private Integer lapsetOrder;

    @Getter
    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "vanhempi_id")
    @OrderColumn(name = "lapset_order")
    @AuditMappedBy(mappedBy = "vanhempi", positionMappedBy = "lapsetOrder")
    private List<SisaltoViite> lapset = new ArrayList<>();

    @Getter
    @Setter
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "tekstikappale_id")
    private TekstiKappale tekstiKappale;

    @Getter
    @Setter
    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "taiteenala_id")
    private Taiteenala taiteenala;

    @Getter
    @Setter
    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "vaihe_id")
    private TaiteenalanVaihe vaihe;

    @Getter
    @Setter
    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "opintokokonaisuus_id")
    private TaiteenOpintokokonaisuus opintokokonaisuus;

    public SisaltoViite() {
    }

    public SisaltoViite(Opetussuunnitelma owner, SisaltoTyyppi tyyppi) {
        this.owner = owner;
        this.tyyppi = tyyppi;
    }

    /**
     * Lisää lapsen annettuun kohtaan. Indeksi rajataan lapsilistan kokoon.
     */
    public void addLapsi(SisaltoViite lapsi, int indeksi) {
        lapsi.vanhempi = this;
        lapsi.owner = this.owner;
        lapset.add(Math.max(0, Math.min(indeksi, lapset.size())), lapsi);
    }

    public void addLapsi(SisaltoViite lapsi) {
        addLapsi(lapsi, lapset.size());
    }

    public void removeLapsi(SisaltoViite lapsi) {
        lapset.remove(lapsi);
        lapsi.vanhempi = null;
    }

    public SisaltoViite getRoot() {
        SisaltoViite root = this;
        while (root.getVanhempi() != null) {
            root = root.getVanhempi();
        }
        return root;
    }

    /**
     * Lähin ylempi solmu annettua tyyppiä (tai solmu itse).
     */
    public SisaltoViite getYlin(SisaltoTyyppi haettava) {
        SisaltoViite solmu = this;
        while (solmu != null && solmu.getTyyppi() != haettava) {
            solmu = solmu.getVanhempi();
        }
        return solmu;
    }

    public Stream<SisaltoViite> alipuu() {
        return Stream.concat(Stream.of(this), lapset.stream().flatMap(SisaltoViite::alipuu));
    }

    @Override
    public LokalisoituTeksti getNimi() {
        if (tekstiKappale != null) {
            return tekstiKappale.getNimi();
        }
        if (opintokokonaisuus != null) {
            return opintokokonaisuus.getNimi();
        }
        return null;
    }

    @Override
    public NavigationType getNavigationType() {
        return tyyppi.getNavigationType();
    }
}
