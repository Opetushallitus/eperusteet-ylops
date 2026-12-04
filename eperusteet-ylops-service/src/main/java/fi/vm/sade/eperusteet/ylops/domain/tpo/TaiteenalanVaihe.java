package fi.vm.sade.eperusteet.ylops.domain.tpo;

import fi.vm.sade.eperusteet.ylops.domain.AbstractAuditedReferenceableEntity;
import fi.vm.sade.eperusteet.ylops.domain.HistoriaTapahtuma;
import fi.vm.sade.eperusteet.ylops.domain.oppiaine.VapaatekstiPaikallinentarkennus;
import fi.vm.sade.eperusteet.ylops.domain.teksti.LokalisoituTeksti;
import fi.vm.sade.eperusteet.ylops.dto.navigation.NavigationType;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Audited
@Table(name = "tpo_taiteenala_vaihe")
public class TaiteenalanVaihe extends AbstractAuditedReferenceableEntity {

    @Getter
    @OneToMany(fetch = FetchType.LAZY, cascade = {CascadeType.MERGE, CascadeType.PERSIST}, orphanRemoval = true)
    @JoinTable(name = "tpo_taiteenala_vaihe_vapaatekstit",
            joinColumns = @JoinColumn(name = "vaihe_id"),
            inverseJoinColumns = @JoinColumn(name = "vapaateksti_paikallinentarkennus_id"))
    private List<VapaatekstiPaikallinentarkennus> vapaatTekstit = new ArrayList<>();

    public void setVapaatTekstit(List<VapaatekstiPaikallinentarkennus> vapaatTekstit) {
        this.vapaatTekstit.clear();
        if (vapaatTekstit != null) {
            this.vapaatTekstit.addAll(vapaatTekstit);
        }
    }

    public static TaiteenalanVaihe copy(TaiteenalanVaihe original) {
        TaiteenalanVaihe copy = new TaiteenalanVaihe();
        original.getVapaatTekstit().forEach(vt -> {
            VapaatekstiPaikallinentarkennus vtCopy = new VapaatekstiPaikallinentarkennus();
            vtCopy.setPerusteenVapaaTekstiId(vt.getPerusteenVapaaTekstiId());
            vtCopy.setPaikallinenTarkennus(vt.getPaikallinenTarkennus());
            copy.getVapaatTekstit().add(vtCopy);
        });
        return copy;
    }
}
