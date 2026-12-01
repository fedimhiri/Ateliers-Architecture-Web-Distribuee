package esprit.canditature.repository;

import esprit.canditature.entity.candidature;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CandidatureRepository extends JpaRepository<candidature, Long> {
    boolean existsByCandidateIdAndJobId(long candidateId, long jobId);

    @Query("""
            select c from candidature c
            where (:candidateId is null or c.candidateId = :candidateId)
              and (:jobId is null or c.jobId = :jobId)
            order by c.id
            """)
    List<candidature> findMatching(@Param("candidateId") Long candidateId, @Param("jobId") Long jobId);
}
