package com.assessment.api;

import com.assessment.exception.ApiTimeOutException;
import com.assessment.service.AuthorHistoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MockMvcBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class AuthorHistoryAPITest {

    private AuthorHistoryService service;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp(){
        service = Mockito.mock(AuthorHistoryService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new AuthorHistoryAPI(service)).build();
    }

    @Test
    void shouldReturn200WithJsonResponse() throws  Exception {
        when(service.getAuthorHistory("epaga")).thenReturn(List.of("About text","Article 1","Article 2"));
        mockMvc.perform(get("/api/authors/epaga/history"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.author").value("epaga"))
                .andExpect(jsonPath("$.totalRecords").value(3));

    }

    @Test
    void shouldReturn200WithEmptyJsonResponse() throws  Exception {
        when(service.getAuthorHistory("epaga")).thenReturn(List.of());
        mockMvc.perform(get("/api/authors/epaga/history"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.author").value("epaga"))
                .andExpect(jsonPath("$.totalRecords").value(0))
                .andExpect(jsonPath("$.history").isEmpty());

    }


    @Test
    void shouldReturn504WhenUpStreamTimeout() throws  Exception {
        when(service.getAuthorHistory("epaga")).thenThrow(new ApiTimeOutException("Service timeout error",new RuntimeException()));
        mockMvc.perform(get("/api/authors/epaga/history"))
                .andExpect(status().isGatewayTimeout());

    }

}
