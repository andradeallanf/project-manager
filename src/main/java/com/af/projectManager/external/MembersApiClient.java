package com.af.projectManager.external;

import com.af.projectManager.dto.MemberDTO;
import com.af.projectManager.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Component
public class MembersApiClient {

    private final RestClient restClient;

    public MembersApiClient(RestClient.Builder builder,
                            @Value("${project-manager.members-api.base-url}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    public MemberDTO findById(Long id) {
        try {
            return restClient.get()
                    .uri("/members/{id}", id)
                    .retrieve()
                    .body(MemberDTO.class);
        } catch (HttpClientErrorException ex) {
            if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new ResourceNotFoundException("Membro não encontrado na API externa: " + id);
            }
            throw ex;
        }
    }

}
