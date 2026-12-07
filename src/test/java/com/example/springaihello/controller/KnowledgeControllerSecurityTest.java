package com.example.springaihello.controller;

import com.example.springaihello.dto.GroundedAnswer;
import com.example.springaihello.entity.AppUser;
import com.example.springaihello.repository.AppUserRepository;
import com.example.springaihello.security.JwtAuthFilter;
import com.example.springaihello.security.JwtService;
import com.example.springaihello.security.SecurityConfig;
import com.example.springaihello.service.KnowledgeBaseService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class KnowledgeControllerSecurityTest {

    private static final String TEST_SECRET = "MySuperSecretEnterpriseKeyForSpringAiAssistant2026!";

    @Mock
    private KnowledgeBaseService kbService;

    @Mock
    private AppUserRepository appUserRepository;

    private MockMvc mockMvc;
    private String userToken;
    private String adminToken;

    @BeforeEach
    void setUp() throws Exception {
        JwtService jwtService = new JwtService(TEST_SECRET, 3600000L);
        SecurityConfig securityConfig = new SecurityConfig();
        UserDetailsService userDetailsService = securityConfig.userDetailsService(appUserRepository);
        JwtAuthFilter jwtAuthFilter = new JwtAuthFilter(jwtService, userDetailsService);

        AppUser regularUser = new AppUser("ganesh_user", "encoded", "ROLE_USER");
        AppUser adminUser = new AppUser("ganesh_admin", "encoded", "ROLE_ADMIN");

        lenient().when(appUserRepository.findByUsername("ganesh_user")).thenReturn(Optional.of(regularUser));
        lenient().when(appUserRepository.findByUsername("ganesh_admin")).thenReturn(Optional.of(adminUser));

        userToken = jwtService.generateToken(regularUser);
        adminToken = jwtService.generateToken(adminUser);

        mockMvc = MockMvcBuilders
                .standaloneSetup(new KnowledgeController(kbService))
                .addFilters(jwtAuthFilter)
                .build();
    }

    @Test
    void ingest_AsAdmin_ShouldReturn200Ok() throws Exception {
        when(kbService.ingestDocument(any())).thenReturn(1);

        String body = """
                {
                  "title": "Hyderabad Policy",
                  "content": "3 days hybrid work per week"
                }
                """;

        mockMvc.perform(post("/api/v1/kb/ingest")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("Ingested successfully"))
                .andExpect(jsonPath("$.chunksStored").value(1));
    }

    @Test
    void ask_AsAuthenticatedUser_ShouldReturnGroundedAnswer() throws Exception {
        when(kbService.askKnowledgeBase("What is the limit?"))
                .thenReturn(new GroundedAnswer("INR 15,000", "Hyderabad Policy", true));

        mockMvc.perform(get("/api/v1/kb/ask")
                        .header("Authorization", "Bearer " + userToken)
                        .param("question", "What is the limit?"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answer").value("INR 15,000"))
                .andExpect(jsonPath("$.foundInContext").value(true));
    }
}
