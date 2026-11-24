package ps.qaryati.village;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
public interface VillageRepository extends JpaRepository<VillageEntity, Long> {

    Page<VillageEntity> findByGovernorate(String governorate, Pageable pageable);
    @Query("""
    	    select v
    	    from VillageEntity v
    	    where (:governorate is null or v.governorate = :governorate)
    	      and (
    	          :term is null
    	          or locate(lower(:term), lower(v.currentName)) > 0
    	          or locate(lower(:term), lower(v.englishName)) > 0
    	          or exists (
    	              select a.id
    	              from VillageAliasEntity a
    	              where a.village = v
    	                and locate(lower(:term), lower(a.name)) > 0
    	          )
    	      )
    	    """)
    	Page<VillageEntity> search(
    	        @Param("term") String term,
    	        @Param("governorate") String governorate,
    	        Pageable pageable);
}