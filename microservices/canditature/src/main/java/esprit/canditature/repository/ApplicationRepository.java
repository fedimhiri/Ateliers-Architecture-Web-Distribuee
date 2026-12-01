package esprit.canditature.repository;
import esprit.canditature.Entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ApplicationRepository extends JpaRepository<Application,Long> {
    boolean existsByCandidateIdAndJobId(Long candidateId,Long jobId);
    List<Application> findByCandidateIdOrderByIdDesc(Long candidateId);
    List<Application> findByJobIdOrderByIdDesc(Long jobId);
    List<Application> findByCandidateIdAndJobIdOrderByIdDesc(Long candidateId,Long jobId);
}
