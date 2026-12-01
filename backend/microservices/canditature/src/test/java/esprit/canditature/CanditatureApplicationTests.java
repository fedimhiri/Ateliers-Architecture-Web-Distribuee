package esprit.canditature;

import esprit.canditature.dto.JobResponse;
import esprit.canditature.dto.address;
import esprit.canditature.dto.candidat;
import esprit.canditature.feignClient.candidatClient;
import esprit.canditature.feignClient.jobClient;
import esprit.canditature.repository.CandidatureRepository;
import feign.FeignException;
import feign.Request;
import feign.Response;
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
import java.util.Map;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "eureka.client.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:candidature-test"
})
@AutoConfigureMockMvc
class CanditatureApplicationTests {
    private static final String API = "/mic3/candidature/applications";
    private static final String BODY = """
            {"candidateId":1,"jobId":2,"motivation":"Développement Java"}
            """;

    @Autowired
    private MockMvc http;

    @Autowired
    private CandidatureRepository repository;

    @MockBean
    private candidatClient candidates;

    @MockBean
    private jobClient jobs;

    @BeforeEach
    void prepare() {
        repository.deleteAll();
        when(candidates.findById(1L)).thenReturn(new candidat(1L, "Badia", "Abouhdid",
                "badia@example.com", new address(1L, "Avenue Habib Bourguiba", "12B", "1001", 1L)));
        when(jobs.findById(2L)).thenReturn(job(true));
    }

    @Test
    void createsListsEnrichesUpdatesAndDeletesAnApplication() throws Exception {
        String location = http.perform(post(API).contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.applicationDate").value(LocalDate.now().toString()))
                .andReturn().getResponse().getHeader("Location");

        http.perform(get(API).param("candidateId", "1").param("jobId", "2"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].candidateId").value(1));
        http.perform(get(API).param("jobId", "3"))
                .andExpect(status().isOk()).andExpect(content().json("[]"));
        http.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.candidate.address.houseNumber").value("12B"))
                .andExpect(jsonPath("$.job.name").value("Java"));
        http.perform(put(location).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"motivation\":\"Nouvelle motivation\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.motivation").value("Nouvelle motivation"));
        http.perform(delete(location)).andExpect(status().isNoContent());
        http.perform(get(location)).andExpect(status().isNotFound());
    }

    @Test
    void rejectsDuplicateAndClosedOffer() throws Exception {
        submit(BODY, 201);
        submit(BODY, 409);
        repository.deleteAll();
        when(jobs.findById(2L)).thenReturn(job(false));
        submit(BODY, 409);
    }

    @Test
    void rejectsFutureDateAndBlankMotivation() throws Exception {
        submit(BODY.replace("}", ",\"applicationDate\":\"" + LocalDate.now().plusDays(1) + "\"}"), 400);
        submit(BODY.replace("Développement Java", " "), 400);
    }

    @Test
    void translatesRemoteErrors() throws Exception {
        doThrow(remoteError(404)).when(candidates).findById(1L);
        submit(BODY, 404);
        doThrow(remoteError(503)).when(candidates).findById(1L);
        submit(BODY, 503);
        doThrow(new DecodeException(200, "Invalid JSON", remoteRequest())).when(candidates).findById(1L);
        submit(BODY, 502);
    }

    private void submit(String body, int expectedStatus) throws Exception {
        http.perform(post(API).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().is(expectedStatus));
    }

    private static JobResponse job(boolean available) {
        return new JobResponse(2L, "Java", "Microservices", available, LocalDate.now(), null);
    }

    private static FeignException remoteError(int status) {
        return FeignException.errorStatus("candidate", Response.builder()
                .status(status).reason("Remote error").request(remoteRequest()).build());
    }

    private static Request remoteRequest() {
        return Request.create(Request.HttpMethod.GET, "http://CANDIDAT/api/candidates/1",
                Map.of(), null, StandardCharsets.UTF_8, null);
    }
}
