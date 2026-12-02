package esprit.canditature;

import esprit.canditature.FeignClient.CandidatClient;
import esprit.canditature.FeignClient.JobClient;
import esprit.canditature.dto.Adress;
import esprit.canditature.dto.Candidate;
import esprit.canditature.dto.CategoryResponse;
import esprit.canditature.dto.JobResponse;
import esprit.canditature.repository.CandidatureRepository;
import feign.FeignException;
import feign.Request;
import feign.RetryableException;
import feign.codec.DecodeException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Date;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "eureka.client.enabled=false",
        "spring.cloud.discovery.enabled=false"
})
@AutoConfigureMockMvc
class CanditatureApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CandidatureRepository candidatureRepository;

    @MockBean
    private CandidatClient candidatClient;

    @MockBean
    private JobClient jobClient;

    private Request dummyRequest;
    private Candidate sampleCandidate;
    private JobResponse availableJob;
    private JobResponse unavailableJob;

    @BeforeEach
    void setUp() {
        candidatureRepository.deleteAll();

        dummyRequest = Request.create(
                Request.HttpMethod.GET,
                "http://CANDIDAT/mic1/candidates/1",
                Collections.emptyMap(),
                null,
                StandardCharsets.UTF_8,
                null
        );

        sampleCandidate = new Candidate(
                1L, "Badia", "Abouhdid", "badia@example.com",
                new Adress(1L, "Avenue Habib Bourguiba", "12B", "1001", 1L)
        );

        availableJob = new JobResponse(
                1L, "Java Spring Boot Developer", "Build microservices",
                true, LocalDate.now(), new CategoryResponse(1L, "IT", "Software")
        );

        unavailableJob = new JobResponse(
                2L, "Closed Job", "No longer hiring",
                false, LocalDate.now(), new CategoryResponse(1L, "IT", "Software")
        );
    }

    @Test
    void demoGetCandidat_returns200() throws Exception {
        when(candidatClient.findById(1L)).thenReturn(sampleCandidate);

        mockMvc.perform(get("/mic3/candidature/candidat/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstname").value("Badia"))
                .andExpect(jsonPath("$.address.zipCode").value("1001"));
    }

    @Test
    void scenario1_applyValid_returns201() throws Exception {
        when(candidatClient.findById(1L)).thenReturn(sampleCandidate);
        when(jobClient.findById(1L)).thenReturn(availableJob);

        mockMvc.perform(post("/mic3/candidature/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "candidateId": 1,
                                  "jobId": 1,
                                  "motivation": "Je suis très motivée pour ce poste."
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.candidate.firstname").value("Badia"))
                .andExpect(jsonPath("$.job.name").value("Java Spring Boot Developer"));
    }

    @Test
    void scenario2_applyDuplicate_returns409() throws Exception {
        when(candidatClient.findById(1L)).thenReturn(sampleCandidate);
        when(jobClient.findById(1L)).thenReturn(availableJob);

        String body = """
                {
                  "candidateId": 1,
                  "jobId": 1,
                  "motivation": "Première candidature"
                }
                """;

        mockMvc.perform(post("/mic3/candidature/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/mic3/candidature/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void scenario3_applyUnavailableJob_returns409() throws Exception {
        when(candidatClient.findById(1L)).thenReturn(sampleCandidate);
        when(jobClient.findById(2L)).thenReturn(unavailableJob);

        mockMvc.perform(post("/mic3/candidature/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "candidateId": 1,
                                  "jobId": 2,
                                  "motivation": "Motivation test"
                                }
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void scenario4_applyUnknownCandidate_returns404() throws Exception {
        when(candidatClient.findById(999L))
                .thenThrow(new FeignException.NotFound("Not found", dummyRequest, null, null));

        mockMvc.perform(post("/mic3/candidature/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "candidateId": 999,
                                  "jobId": 1,
                                  "motivation": "Motivation test"
                                }
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void rule5_futureApplicationDate_returns400() throws Exception {
        String futureDate = LocalDate.now().plusDays(2).toString();

        mockMvc.perform(post("/mic3/candidature/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "candidateId": 1,
                                  "jobId": 1,
                                  "motivation": "Motivation test",
                                  "applicationDate": "%s"
                                }
                                """.formatted(futureDate)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void scenario5_serviceUnavailable_returns503() throws Exception {
        when(candidatClient.findById(1L))
                .thenThrow(new RetryableException(
                        503, "Connection refused", Request.HttpMethod.GET,
                        (Date) null, dummyRequest));

        mockMvc.perform(post("/mic3/candidature/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "candidateId": 1,
                                  "jobId": 1,
                                  "motivation": "Motivation test"
                                }
                                """))
                .andExpect(status().isServiceUnavailable());
    }

    @Test
    void decodeError_returns502() throws Exception {
        when(candidatClient.findById(1L))
                .thenThrow(new DecodeException(500, "Invalid JSON", dummyRequest));

        mockMvc.perform(get("/mic3/candidature/candidat/1"))
                .andExpect(status().isBadGateway());
    }

    @Test
    void crud_getList_getById_update_delete() throws Exception {
        when(candidatClient.findById(1L)).thenReturn(sampleCandidate);
        when(jobClient.findById(1L)).thenReturn(availableJob);

        String response = mockMvc.perform(post("/mic3/candidature/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "candidateId": 1,
                                  "jobId": 1,
                                  "motivation": "Initiale"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long id = com.jayway.jsonpath.JsonPath.parse(response).read("$.id", Long.class);

        mockMvc.perform(get("/mic3/candidature/applications")
                        .param("candidateId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(get("/mic3/candidature/applications/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.motivation").value("Initiale"));

        mockMvc.perform(put("/mic3/candidature/applications/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "motivation": "Motivation mise à jour"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.motivation").value("Motivation mise à jour"));

        mockMvc.perform(delete("/mic3/candidature/applications/" + id))
                .andExpect(status().isNoContent());
    }
}
