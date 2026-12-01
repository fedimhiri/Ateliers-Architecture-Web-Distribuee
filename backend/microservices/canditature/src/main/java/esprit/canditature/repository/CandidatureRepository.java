package esprit.canditature.repository;

import esprit.canditature.entity.candidature;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CandidatureRepository
        extends JpaRepository<candidature, Long> {
}