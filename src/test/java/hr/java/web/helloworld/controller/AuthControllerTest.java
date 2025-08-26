package hr.java.web.helloworld.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import hr.java.web.helloworld.dto.AuthRequestDTO;
import hr.java.web.helloworld.dto.RefreshTokenRequestDTO;
import hr.java.web.helloworld.service.JwtService;
import hr.java.web.helloworld.service.RefreshTokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import hr.java.web.helloworld.filter.JwtAuthFilter;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthenticationManager authenticationManager;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private RefreshTokenService refreshTokenService;

    // Mock the JWT filter so the slice test doesn't try to wire the real filter chain
    @MockBean
    private JwtAuthFilter jwtAuthFilter;

    @Autowired
    private ObjectMapper objectMapper;

    @Mock
    private Authentication authentication;

    private AuthRequestDTO authRequestDTO;

    @BeforeEach
    void setUp() {
        authRequestDTO = new AuthRequestDTO();
        authRequestDTO.setUsername("user");
        authRequestDTO.setPassword("user");
    }

    @Test
    @WithMockUser
    void testAuthenticateAndGetToken_Success() throws Exception {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(refreshTokenService.createRefreshToken("user")).thenAnswer(invocation -> {
            hr.java.web.helloworld.domain.RefreshToken rt = new hr.java.web.helloworld.domain.RefreshToken();
            rt.setToken("refresh-token-123");
            return rt;
        });
        when(jwtService.generateToken("user")).thenReturn("access-token-123");

        mockMvc.perform(post("/auth/api/v1/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(authRequestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("access-token-123"))
                .andExpect(jsonPath("$.token").value("refresh-token-123"));

        verify(authenticationManager, times(1)).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(refreshTokenService, times(1)).createRefreshToken("user");
        verify(jwtService, times(1)).generateToken("user");
    }

    @Test
    @WithMockUser
    void testAuthenticateAndGetToken_Failure() throws Exception {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(false);

        mockMvc.perform(post("/auth/api/v1/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(authRequestDTO)))
                .andExpect(status().isInternalServerError());

        verify(authenticationManager, times(1)).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(refreshTokenService, never()).createRefreshToken(anyString());
        verify(jwtService, never()).generateToken(anyString());
    }

    @Test
    @WithMockUser
    void testRefreshToken_Success() throws Exception {
        hr.java.web.helloworld.domain.RefreshToken rt = new hr.java.web.helloworld.domain.RefreshToken();
        hr.java.web.helloworld.domain.UserInfo ui = new hr.java.web.helloworld.domain.UserInfo();
        ui.setUsername("user");
        rt.setToken("refresh-token-123");
        rt.setUserInfo(ui);

        RefreshTokenRequestDTO req = new RefreshTokenRequestDTO();
        req.setToken("refresh-token-123");

        when(refreshTokenService.findByToken("refresh-token-123")).thenReturn(Optional.of(rt));
        when(refreshTokenService.verifyExpiration(rt)).thenReturn(rt);
        when(jwtService.generateToken("user")).thenReturn("new-access-token");

        mockMvc.perform(post("/auth/api/v1/refreshToken")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("new-access-token"))
                .andExpect(jsonPath("$.token").value("refresh-token-123"));

        verify(refreshTokenService, times(1)).findByToken("refresh-token-123");
        verify(refreshTokenService, times(1)).verifyExpiration(rt);
        verify(jwtService, times(1)).generateToken("user");
    }

    @Test
    @WithMockUser
    void testRefreshToken_Failure() throws Exception {
        RefreshTokenRequestDTO req = new RefreshTokenRequestDTO();
        req.setToken("bad-token");

        when(refreshTokenService.findByToken("bad-token")).thenReturn(Optional.empty());

        mockMvc.perform(post("/auth/api/v1/refreshToken")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isInternalServerError());

        verify(refreshTokenService, times(1)).findByToken("bad-token");
        verify(refreshTokenService, never()).verifyExpiration(any());
        verify(jwtService, never()).generateToken(anyString());
    }
}
