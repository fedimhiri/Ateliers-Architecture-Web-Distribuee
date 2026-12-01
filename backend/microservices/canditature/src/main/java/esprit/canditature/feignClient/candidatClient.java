package esprit.canditature.feignClient;

import esprit.canditature.dto.candidat;
import feign.Feign;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Scope;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "CANDIDAT", configuration = candidatClient.DirectFeign.class)
public interface candidatClient {
    @GetMapping("/api/candidates/{id}")
    candidat findById(@PathVariable("id") Long id);

    class DirectFeign {
        @Bean
        @Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
        Feign.Builder candidateFeignBuilder() {
            return Feign.builder();
        }
    }
}
