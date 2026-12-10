package com.acel.webdev2.security;

import com.acel.webdev2.config.SecurityConfiguration;
import com.acel.webdev2.controller.AuthenticationController;
import com.acel.webdev2.controller.toolshare.MemberCertificationController;
import com.acel.webdev2.controller.toolshare.ToolShareController;
import com.acel.webdev2.exception.GlobalExceptionHandler;
import com.acel.webdev2.model.toolshare.Member;
import com.acel.webdev2.repository.toolshare.BorrowingRepository;
import com.acel.webdev2.repository.toolshare.MemberRepository;
import com.acel.webdev2.repository.toolshare.StorageLocationRepository;
import com.acel.webdev2.repository.toolshare.ToolRepository;
import com.acel.webdev2.service.toolshare.MemberCertificationService;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {
        ToolShareController.class,
        MemberCertificationController.class,
        AuthenticationController.class
})
@Import({SecurityConfiguration.class, GlobalExceptionHandler.class})
class SecurityAuthorizationTest {

    private static final String READER_PASSWORD = "Reader-test-" + UUID.randomUUID();
    private static final String MANAGER_PASSWORD = "Manager-test-" + UUID.randomUUID();
    private static final String INVALID_PASSWORD = "Invalid-test-" + UUID.randomUUID();

    @DynamicPropertySource
    static void securityAccounts(DynamicPropertyRegistry registry) {
        registry.add("app.security.reader.username", () -> "reader-test");
        registry.add("app.security.reader.password", () -> READER_PASSWORD);
        registry.add("app.security.manager.username", () -> "manager-test");
        registry.add("app.security.manager.password", () -> MANAGER_PASSWORD);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private MemberRepository members;

    @MockitoBean
    private ToolRepository tools;

    @MockitoBean
    private BorrowingRepository borrowings;

    @MockitoBean
    private StorageLocationRepository locations;

    @MockitoBean
    private MemberCertificationService certificationService;

    @Test
    void anonymousProtectedApiReadReturnsJson401() throws Exception {
        mockMvc.perform(get("/api/toolshare/members"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void anonymousDashboardRedirectsToPublicLoginPage() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("/login.html"));

        mockMvc.perform(get("/login.html"))
                .andExpect(status().isOk());
    }

    @Test
    void validLoginCreatesAnAuthenticatedSession() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .param("username", "manager-test")
                        .param("password", MANAGER_PASSWORD))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Signed in."))
                .andReturn();

        MockHttpSession session = (MockHttpSession) result.getRequest().getSession(false);
        assertTrue(session != null);
        mockMvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("manager-test"));
    }

    @Test
    void invalidPasswordReturns401WithoutRedirectingToHtml() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .param("username", "manager-test")
                        .param("password", INVALID_PASSWORD))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value("Invalid username or password."));
    }

    @Test
    @WithMockUser(username = "reader-test", roles = "READER")
    void readerCanReadMembers() throws Exception {
        when(members.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/toolshare/members"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    @WithMockUser(username = "reader-test", roles = "READER")
    void readerCannotMutateEvenWithValidCsrf() throws Exception {
        mockMvc.perform(post("/api/toolshare/members")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(memberPayload()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message")
                        .value("Forbidden: your role cannot perform this action."));

        verify(members, never()).save(any(Member.class));
    }

    @Test
    @WithMockUser(username = "manager-test", roles = "MANAGER")
    void managerMutationWithoutCsrfReturnsSpecific403() throws Exception {
        mockMvc.perform(post("/api/toolshare/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(memberPayload()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Missing or invalid CSRF token."));

        verify(members, never()).save(any(Member.class));
    }

    @Test
    @WithMockUser(username = "manager-test", roles = "MANAGER")
    void managerCanCreateMemberWithValidCsrf() throws Exception {
        when(members.existsById(401)).thenReturn(false);
        when(members.save(any(Member.class))).thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(post("/api/toolshare/members")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(memberPayload()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.memberId").value(401));
    }

    @Test
    @WithMockUser(username = "reader-test", roles = "READER")
    void missingMemberReadReturnsJson404() throws Exception {
        when(members.findById(404)).thenReturn(java.util.Optional.empty());

        mockMvc.perform(get("/api/toolshare/members/404"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "manager-test", roles = "MANAGER")
    void invalidMemberPayloadReturnsFieldValidation400() throws Exception {
        mockMvc.perform(post("/api/toolshare/members")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "memberId": 0,
                                  "name": " ",
                                  "phone": "555-0402",
                                  "membershipStartDate": "2026-12-10"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors[0].field").exists());
    }

    @Test
    @WithMockUser(username = "manager-test", roles = "MANAGER")
    void registrationConstraintFailureReturnsSanitizedConflict() throws Exception {
        doThrow(new DataIntegrityViolationException("database constraint detail"))
                .when(certificationService).registerMemberWithCertification(
                        eq(402), eq("API Conflict Member"), eq("555-0402"),
                        eq(java.time.LocalDate.of(2026, 12, 10)), eq(999999),
                        eq(java.time.LocalDate.of(2026, 12, 10)));

        mockMvc.perform(post("/api/toolshare/register-member-certification")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "memberId": 402,
                                  "name": "API Conflict Member",
                                  "phone": "555-0402",
                                  "membershipStartDate": "2026-12-10",
                                  "certificationId": 999999,
                                  "completionDate": "2026-12-10"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message")
                        .value("The change conflicts with existing related records."))
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("database constraint detail"))));
    }

    @Test
    @WithMockUser(username = "reader-test", roles = "READER")
    void currentUserResponseShowsRoleWithoutCredentials() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("reader-test"))
                .andExpect(jsonPath("$.roles[0]").value("ROLE_READER"))
                .andReturn();

        JsonNode response = objectMapper.readTree(result.getResponse().getContentAsString());
        assertFalse(response.has("password"));
        assertFalse(response.has("passwordHash"));
    }

    @Test
    void logoutInvalidatesTheAuthenticatedSession() throws Exception {
        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .param("username", "manager-test")
                        .param("password", MANAGER_PASSWORD))
                .andExpect(status().isOk())
                .andReturn();
        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);

        MvcResult csrfResult = mockMvc.perform(get("/api/auth/csrf").session(session))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode token = objectMapper.readTree(csrfResult.getResponse().getContentAsString());
        String headerName = token.get("headerName").asText();
        String csrfValue = token.get("token").asText();

        mockMvc.perform(post("/api/auth/logout")
                        .session(session)
                        .header(headerName, csrfValue))
                .andExpect(status().isNoContent());

        assertTrue(session.isInvalid());
        mockMvc.perform(get("/api/toolshare/members"))
                .andExpect(status().isUnauthorized());
    }

    private String memberPayload() {
        return """
                {
                  "memberId": 401,
                  "name": "Security Test Member",
                  "phone": "555-0401",
                  "membershipStartDate": "2026-12-10"
                }
                """;
    }
}
