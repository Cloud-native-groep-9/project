package be.ucll.cloudnative.groep9.wallet.controller;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

import be.ucll.cloudnative.groep9.user.model.User;
import be.ucll.cloudnative.groep9.user.repository.UserRepository;
import be.ucll.cloudnative.groep9.wallet.dto.ChangeBudgetDto;
import be.ucll.cloudnative.groep9.wallet.dto.CreateWalletDto;
import be.ucll.cloudnative.groep9.wallet.model.Wallet;
import be.ucll.cloudnative.groep9.wallet.model.WalletId;
import be.ucll.cloudnative.groep9.wallet.repository.WalletRepository;

@SpringBootTest
@AutoConfigureMockMvc
public class WalletControllerTest {

    private final WalletRepository walletRepository;
    private final UserRepository userRepository;

    private final MockMvc mockMvc;
    private final ObjectMapper objectMapper;

    @Autowired
    public WalletControllerTest(MockMvc mockMvc, ObjectMapper objectMapper, WalletRepository walletRepository,
            UserRepository userRepository) {
        this.mockMvc = mockMvc;
        this.objectMapper = objectMapper;
        this.walletRepository = walletRepository;
        this.userRepository = userRepository;
    }

    private final String randomId = new WalletId().toString();

    private User u1;
    private Wallet w1;
    private Wallet w2;

    @BeforeEach
    private void setup() {
        walletRepository.deleteAll();
        userRepository.deleteAll();

        w1 = new Wallet("Main Savings");
        w1.setBudget(new BigDecimal("500"));
        w1.setBalance(new BigDecimal("5000"));

        w2 = new Wallet("Market Investments");
        w2.setBudget(new BigDecimal("1200"));
        w2.setBalance(new BigDecimal("2400"));

        walletRepository.saveAll(List.of(w1, w2));

        u1 = new User("Raf", "raf@cloudnative", "1234");

        userRepository.save(u1);
    }

    @Test
    @WithMockUser(username = "raf@cloudnative")
    void given_existing_walletId_when_getWalletById_then_wallet_is_returned() throws Exception {
        // given
        assertEquals(2, walletRepository.count());

        // when + then
        mockMvc.perform(get("/wallet/id").param("id", w1.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(w1.getId())))
                .andExpect(content().string(containsString(w1.getName())))
                .andExpect(content().string(containsString(w1.getBudget().toString())))
                .andExpect(content().string(containsString(w1.getBalance().toString())));
    }

    @Test
    @WithMockUser(username = "raf@cloudnative")
    void given_non_existing_walletId_when_getWalletById_then_404_is_returned() throws Exception {
        // given
        assertEquals(2, walletRepository.count());

        // when + then
        mockMvc.perform(get("/wallet/id").param("id", randomId))
                .andExpect(status().isNotFound())
                .andExpect(content().string(containsString("Wallet not found: " + randomId)));
    }

    @Test
    @WithMockUser(username = "raf@cloudnative")
    void given_valid_wallet_when_createWallet_then_wallet_is_created() throws Exception {
        // given
        final var reqBody = new CreateWalletDto(
                "Travel wallet",
                new BigDecimal("250"),
                new BigDecimal("2000"));

        // when
        mockMvc.perform(
                post("/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reqBody)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Travel wallet")))
                .andExpect(content().string(containsString("250")))
                .andExpect(content().string(containsString("2000")));

        // then
        assertEquals(3, walletRepository.count());
    }

    @Test
    @WithMockUser(username = "raf@cloudnative")
    void given_invalid_wallet_when_createWallet_then_400_is_returned() throws Exception {
        // given
        final var reqBody = new CreateWalletDto(null, null, null);

        // when + then
        mockMvc.perform(
                post("/wallet").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reqBody)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "raf@cloudnative")
    void given_negative_budget_when_createWallet_then_bad_request_is_returned() throws Exception {
        // given
        final var reqBody = new CreateWalletDto(
                "Invalid wallet",
                new BigDecimal("-1.00"),
                new BigDecimal("2000.00"));

        // when + then
        mockMvc.perform(
                post("/wallet").contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reqBody)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "raf@cloudnative")
    void given_existing_wallet_when_updateBudget_then_wallet_budget_is_updated() throws Exception {
        // given
        final var reqBody = new ChangeBudgetDto(
                w1.getId(),
                new BigDecimal("750.00"));

        // when + then
        mockMvc.perform(put("/wallet/budget")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(reqBody)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(w1.getId())))
                .andExpect(content().string(containsString(w1.getName())))
                .andExpect(content().string(containsString("750.00")))
                .andExpect(content().string(containsString(w1.getBalance().toString())));
    }

    @Test
    @WithMockUser(username = "raf@cloudnative")
    void given_non_existing_wallet_when_updateBudget_then_404_is_returned() throws Exception {
        // given
        final var reqBody = new ChangeBudgetDto(
                randomId,
                new BigDecimal("750.00"));

        // when + then
        mockMvc.perform(put("/wallet/budget")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(reqBody)))
                .andExpect(status().isNotFound())
                .andExpect(content().string(containsString("Wallet not found: " + randomId)));
    }

    @Test
    @WithMockUser(username = "raf@cloudnative")
    void given_missing_walletId_when_updateBudget_then_bad_request_is_returned() throws Exception {
        // given
        final var reqBody = new ChangeBudgetDto(
                null,
                new BigDecimal("750.00"));

        // when + then
        mockMvc.perform(put("/wallet/budget")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(reqBody)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "raf@cloudnative")
    void given_missing_budget_when_updateBudget_then_bad_request_is_returned() throws Exception {
        // given
        final var reqBody = new ChangeBudgetDto(
                w1.getId(),
                null);

        // when + then
        mockMvc.perform(put("/wallet/budget")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(reqBody)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "raf@cloudnative")
    void given_existing_walletId_when_deleteWallet_then_wallet_is_removed() throws Exception {
        // given
        assertEquals(2, walletRepository.count());

        // when
        mockMvc.perform(delete("/wallet/delete")
                .param("id", w1.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Wallet deleted successfully"))
                .andExpect(jsonPath("$.walletId").value(w1.getId()));

        // then
        assertEquals(1, walletRepository.count());
    }

    @Test
    @WithMockUser(username = "raf@cloudnative")
    void given_non_existing_walletId_when_deleteWallet_then_404_is_returned() throws Exception {
        // given
        assertEquals(2, walletRepository.count());

        // when + then
        mockMvc.perform(delete("/wallet/delete").param("id", randomId))
                .andExpect(status().isNotFound());
    }
}