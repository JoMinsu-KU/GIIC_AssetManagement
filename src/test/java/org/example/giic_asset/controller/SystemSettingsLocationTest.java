package org.example.giic_asset.controller;

import org.example.giic_asset.common.exception.GlobalExceptionHandler;
import org.example.giic_asset.dto.asset.AssetLocationCreateRequest;
import org.example.giic_asset.service.AssetCategoryService;
import org.example.giic_asset.service.AssetLocationService;
import org.example.giic_asset.service.UserAccessService;
import org.junit.jupiter.api.*;
import org.springframework.context.annotation.*;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class SystemSettingsLocationTest {
    private AnnotationConfigApplicationContext context;
    private SystemSettingsController controller;
    private AssetLocationService locationService;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        context = new AnnotationConfigApplicationContext(TestConfig.class);
        controller = context.getBean(SystemSettingsController.class);
        locationService = context.getBean(AssetLocationService.class);
        mvc = standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build();
        authenticate("SUPER");
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
        context.close();
    }

    @Test
    void superAdminCanRegisterAndReadLocationsThroughApi() throws Exception {
        when(locationService.create("AI연구실")).thenReturn("AI연구실");
        when(locationService.getLocations()).thenReturn(List.of("AI연구실", "기존 연구실"));
        mvc.perform(post("/api/admin/locations").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"AI연구실\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data").value("AI연구실"));
        mvc.perform(get("/api/admin/locations")).andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0]").value("AI연구실"));
    }

    @Test
    void invalidPayloadsReturnBadRequestWithoutWriting() throws Exception {
        for (String content : List.of("{}", "{\"name\":\"  \"}", "{\"name\":\"" + "a".repeat(256) + "\"}")) {
            mvc.perform(post("/api/admin/locations").contentType(MediaType.APPLICATION_JSON).content(content))
                    .andExpect(status().isBadRequest());
        }
        verifyNoInteractions(locationService);
    }

    @Test
    void ordinaryUsersAndAdminsCannotManageLocations() {
        for (String role : List.of("USER", "ADMIN")) {
            authenticate(role);
            assertThatThrownBy(() -> controller.createLocation(new AssetLocationCreateRequest("연구실")))
                    .isInstanceOf(AccessDeniedException.class);
            assertThatThrownBy(() -> controller.getLocations()).isInstanceOf(AccessDeniedException.class);
        }
        verifyNoInteractions(locationService);
    }

    private void authenticate(String role) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                "test-user", "unused", AuthorityUtils.createAuthorityList("ROLE_" + role)));
    }

    @Configuration
    @EnableMethodSecurity
    static class TestConfig {
        @Bean AssetLocationService locationService() { return mock(AssetLocationService.class); }
        @Bean SystemSettingsController controller(AssetLocationService locationService) {
            return new SystemSettingsController(mock(UserAccessService.class), mock(AssetCategoryService.class), locationService);
        }
    }
}
