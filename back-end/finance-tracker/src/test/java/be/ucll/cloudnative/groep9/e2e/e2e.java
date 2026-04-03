package be.ucll.cloudnative.groep9.e2e;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

import be.ucll.cloudnative.groep9.transactions.dto.TransactionInput;
import be.ucll.cloudnative.groep9.transactions.model.Category;
import be.ucll.cloudnative.groep9.transactions.model.Transaction;
import be.ucll.cloudnative.groep9.transactions.model.TransactionId;
import be.ucll.cloudnative.groep9.transactions.repository.TransactionRepository;
import be.ucll.cloudnative.groep9.user.dto.UserInput;
import be.ucll.cloudnative.groep9.user.model.User;
import be.ucll.cloudnative.groep9.user.model.UserId;
import be.ucll.cloudnative.groep9.user.repository.UserRepository;
import be.ucll.cloudnative.groep9.wallet.dto.ChangeBudgetDto;
import be.ucll.cloudnative.groep9.wallet.dto.CreateWalletDto;
import be.ucll.cloudnative.groep9.wallet.model.Wallet;
import be.ucll.cloudnative.groep9.wallet.model.WalletId;
import be.ucll.cloudnative.groep9.wallet.repository.WalletRepository;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
public class e2e {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WalletRepository walletRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @BeforeEach
    void setup() {
        transactionRepository.deleteAll();
        walletRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void given_complete_flow_when_create_user_wallet_transaction_then_all_entities_linked() throws Exception {
        UserId userId;
        WalletId walletId;
        TransactionId transactionId;

        // 1. CREATE USER
        // given
        UserInput userInput = new UserInput("John Doe", "john@example.com", "Password123!", null, null);

        // when
        mockMvc.perform(post("/users/signup") // Pad aangepast naar signup conform UserController
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userInput)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("John Doe")));

        // then
        assertEquals(1, userRepository.count());
        User createdUser = userRepository.findAll().get(0);
        userId = new UserId(createdUser.getId().id());

        // 2. CREATE WALLET
        // given
        CreateWalletDto walletDto = new CreateWalletDto("John's Main Wallet", new BigDecimal("2000.00"));

        // when
        mockMvc.perform(post("/wallet")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(walletDto)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("John's Main Wallet")));

        // then
        assertEquals(1, walletRepository.count());
        Wallet createdWallet = walletRepository.findAll().get(0);
        walletId = new WalletId(createdWallet.getId().id());

        // 3. CREATE TRANSACTION FOR WALLET
        // given
        TransactionInput transactionInput = new TransactionInput(
                new BigDecimal("150.00"),
                "Grocery shopping",
                Category.GROCERIES,
                List.of(walletId), // walletId is al een WalletId object in jouw setup
                new TransactionId(UUID.randomUUID()));

        // when
        mockMvc.perform(post("/transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(transactionInput)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Grocery shopping")));

        // then
        assertEquals(1, transactionRepository.count());
        Transaction createdTransaction = transactionRepository.findAll().get(0);
        transactionId = new TransactionId(createdTransaction.getId().id());

        // 4. VERIFY READS
        mockMvc.perform(get("/wallet/id")
                .param("id", walletId.id().toString()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("John's Main Wallet")));

        mockMvc.perform(get("/transactions"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Grocery shopping")));

        // 5. UPDATE WALLET BUDGET
        // given
        ChangeBudgetDto budgetDto = new ChangeBudgetDto(walletId, new BigDecimal("1850.00"));

        // when + then
        mockMvc.perform(put("/wallet/budget")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(budgetDto)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("1850.00")));

        // 6. CLEANUP
        mockMvc.perform(delete("/transactions/" + transactionId.id()))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/wallet/delete")
                .param("id", walletId.id().toString()))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/users/" + userId.id()))
                .andExpect(status().isOk());

        // FINAL VERIFICATION
        assertEquals(0, userRepository.count());
        assertEquals(0, walletRepository.count());
        assertEquals(0, transactionRepository.count());
    }
}