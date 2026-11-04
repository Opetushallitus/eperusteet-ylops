package fi.vm.sade.eperusteet.ylops.repository.sisalto;

import fi.vm.sade.eperusteet.ylops.domain.sisalto.SisaltoViite;
import fi.vm.sade.eperusteet.ylops.repository.version.JpaWithVersioningRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SisaltoViiteRepository extends JpaWithVersioningRepository<SisaltoViite, Long> {

    @Query("SELECT sv FROM SisaltoViite sv WHERE sv.owner.id = :opsId AND sv.vanhempi IS NULL")
    SisaltoViite findRoot(@Param("opsId") Long opsId);

    @Query("SELECT sv FROM SisaltoViite sv WHERE sv.owner.id = :opsId AND sv.id = :id")
    SisaltoViite findOneByOwnerIdAndId(@Param("opsId") Long opsId, @Param("id") Long id);
}
