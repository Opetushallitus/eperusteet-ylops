package fi.vm.sade.eperusteet.ylops.domain.tpo;

import fi.vm.sade.eperusteet.ylops.domain.AbstractAuditedReferenceableEntity;
import fi.vm.sade.eperusteet.ylops.domain.teksti.LokalisoituTeksti;
import fi.vm.sade.eperusteet.ylops.domain.validation.ValidHtml;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

/**
 * Taiteenalan opetussuunnitelmakohtainen sisältö. Sijainti rakenteessa ja viittaus perusteen taiteenalaan ovat
 * SisaltoViite-solmulla.
 */
@Entity
@Audited
@Table(name = "tpo_taiteenala")
public class Taiteenala extends AbstractAuditedReferenceableEntity {

    @Getter
    @Setter
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    @ValidHtml(whitelist = ValidHtml.WhitelistType.NORMAL)
    private LokalisoituTeksti paikallinenTarkennus;

    public static Taiteenala copy(Taiteenala original) {
        Taiteenala copy = new Taiteenala();
        copy.setPaikallinenTarkennus(original.getPaikallinenTarkennus());
        return copy;
    }
}
