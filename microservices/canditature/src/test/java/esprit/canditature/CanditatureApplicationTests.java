package esprit.canditature;

import esprit.canditature.dto.*;
import esprit.canditature.feignClient.*;
import esprit.canditature.repository.ApplicationRepository;
import feign.FeignException;
import feign.codec.DecodeException;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import java.time.LocalDate;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties={"eureka.client.enabled=false","spring.cloud.discovery.enabled=false","spring.datasource.url=jdbc:h2:mem:applications_test;DB_CLOSE_DELAY=-1","spring.jpa.hibernate.ddl-auto=create-drop"})
@AutoConfigureMockMvc
class CanditatureApplicationTests {
    @Autowired MockMvc mvc;
    @Autowired ApplicationRepository repo;
    @MockBean CandidatClient candidates;
    @MockBean JobClient jobs;
    static final String URL="/mic3/candidature/applications";
    static final String BODY="{\"candidateId\":1,\"jobId\":2,\"motivation\":\"Backend development\"}";
    @BeforeEach void setup(){
        repo.deleteAll();
        when(candidates.findById(1L)).thenReturn(new Candidate(1L,"Badia","Test","test@example.com",null));
        when(jobs.findById(2L)).thenReturn(new JobDto(2L,"Developer","Java",true,LocalDate.now()));
    }
    private org.springframework.test.web.servlet.ResultActions submit(String body) throws Exception {
        return mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(body));
    }
    @Test void crudAndDuplicate() throws Exception {
        submit(BODY).andExpect(status().isCreated()).andExpect(jsonPath("$.applicationDate").value(LocalDate.now().toString()));
        submit(BODY).andExpect(status().isConflict());
        Long id=repo.findAll().get(0).getId();
        mvc.perform(get(URL).param("candidateId","1").param("jobId","2")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get(URL+"/"+id)).andExpect(status().isOk()).andExpect(jsonPath("$.candidate.id").value(1)).andExpect(jsonPath("$.job.id").value(2));
        mvc.perform(put(URL+"/"+id).contentType(MediaType.APPLICATION_JSON).content("{\"motivation\":\"Updated\"}")).andExpect(status().isOk()).andExpect(jsonPath("$.motivation").value("Updated"));
        mvc.perform(delete(URL+"/"+id)).andExpect(status().isNoContent());
        mvc.perform(get(URL+"/"+id)).andExpect(status().isNotFound());
    }
    @Test void closedJob() throws Exception {
        when(jobs.findById(2L)).thenReturn(new JobDto(2L,"Developer","Java",false,LocalDate.now()));
        submit(BODY).andExpect(status().isConflict());
    }
    @Test void invalidDateAndMotivation() throws Exception {
        submit(BODY.replace("}",",\"applicationDate\":\""+LocalDate.now().plusDays(1)+"\"}")).andExpect(status().isBadRequest());
        submit(BODY.replace("Backend development"," ")).andExpect(status().isBadRequest());
    }
    @Test void upstreamErrors() throws Exception {
        FeignException.NotFound missing=mock(FeignException.NotFound.class);
        doThrow(missing).when(candidates).findById(1L);
        submit(BODY).andExpect(status().isNotFound());
        FeignException.ServiceUnavailable unavailable=mock(FeignException.ServiceUnavailable.class);
        when(unavailable.status()).thenReturn(503);
        doThrow(unavailable).when(candidates).findById(1L);
        submit(BODY).andExpect(status().isServiceUnavailable());
        doThrow(mock(DecodeException.class)).when(candidates).findById(1L);
        submit(BODY).andExpect(status().isBadGateway());
    }
}
