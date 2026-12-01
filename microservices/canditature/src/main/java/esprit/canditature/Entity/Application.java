package esprit.canditature.Entity;
import jakarta.persistence.*;
import java.time.LocalDate;
@Entity
@Table(name="applications", uniqueConstraints=@UniqueConstraint(name="uk_candidate_job", columnNames={"candidate_id","job_id"}), indexes=@Index(name="idx_application_job",columnList="job_id"))
public class Application {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="candidate_id",nullable=false,updatable=false) private Long candidateId;
    @Column(name="job_id",nullable=false,updatable=false) private Long jobId;
    @Column(nullable=false,length=4000) private String motivation;
    @Column(name="application_date",nullable=false) private LocalDate applicationDate;
    protected Application() {}
    public Application(Long candidateId, Long jobId, String motivation, LocalDate applicationDate) {
        this.candidateId=candidateId; this.jobId=jobId; this.motivation=motivation; this.applicationDate=applicationDate;
    }
    public Long getId(){return id;}
    public Long getCandidateId(){return candidateId;}
    public Long getJobId(){return jobId;}
    public String getMotivation(){return motivation;}
    public LocalDate getApplicationDate(){return applicationDate;}
    public void setMotivation(String motivation){this.motivation=motivation;}
    public void setApplicationDate(LocalDate date){this.applicationDate=date;}
}
