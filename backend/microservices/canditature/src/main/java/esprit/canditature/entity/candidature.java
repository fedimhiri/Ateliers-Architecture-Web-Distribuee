package esprit.canditature.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "candidature")
public class candidature {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private long candidateId;
    private long jobId;
    private String motivation;
    private LocalDate applicationDate;

    public candidature() {
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getCandidateId() {
        return candidateId;
    }

    public void setCandidateId(long candidateId) {
        this.candidateId = candidateId;
    }

    public long getJobId() {
        return jobId;
    }

    public void setJobId(long jobId) {
        this.jobId = jobId;
    }

    public String getMotivation() {
        return motivation;
    }

    public void setMotivation(String motivation) {
        this.motivation = motivation;
    }

    public LocalDate getApplicationDate() {
        return applicationDate;
    }

    public void setApplicationDate(LocalDate applicationDate) {
        this.applicationDate = applicationDate;
    }
}