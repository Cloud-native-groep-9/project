package be.ucll.cloudnative.groep9.e2e;

import be.ucll.cloudnative.groep9.transactions.dto.TransactionInput;
import be.ucll.cloudnative.groep9.transactions.model.Category;
import be.ucll.cloudnative.groep9.transactions.model.Transaction;
import be.ucll.cloudnative.groep9.user.dto.UserDTO;
import be.ucll.cloudnative.groep9.user.model.*;
import be.ucll.cloudnative.groep9.wallet.dto.ChangeBudgetDto;
import be.ucll.cloudnative.groep9.wallet.dto.CreateWalletDto;
import be.ucll.cloudnative.groep9.wallet.model.Wallet;
import be.ucll.cloudnative.groep9.wallet.repository.WalletRepository;
import be.ucll.cloudnative.groep9.transactions.repository.TransactionRepository;
import be.ucll.cloudnative.groep9.user.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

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
                userRepository.deleteAll();
                walletRepository.deleteAll();
                transactionRepository.deleteAll();
        }

        @Test
        void given_complete_flow_when_create_user_wallet_transaction_then_all_entities_linked() throws Exception {
                UUID userId, walletId, transactionId;

                // CREATE USER
                // given
                UserDTO userDto = new UserDTO("John Doe", "john@example.com", "password123");

                // when
                mockMvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(userDto)))
                                .andExpect(status().isOk())
                                .andExpect(content().string(containsString("John Doe")))
                                .andExpect(content().string(containsString("john@example.com")));

                // then
                assertEquals(1, userRepository.count());

                // CREATE WALLET
                // given
                CreateWalletDto walletDto = new CreateWalletDto("John's Main Wallet", new BigDecimal("2000.00"),
                                new BigDecimal("4000.00"));

                // when
                mockMvc.perform(post("/wallet").contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(walletDto)))
                                .andExpect(status().isOk())
                                .andExpect(content().string(containsString("John's Main Wallet")))
                                .andExpect(content().string(containsString("2000.00")))
                                .andExpect(content().string(containsString("4000.00")));

                // then
                assertEquals(1, walletRepository.count());
                Wallet createdWallet = walletRepository.findAll().get(0);
                walletId = createdWallet.getId().id();

                // CREATE TRANSACTION FOR WALLET
                // given
                TransactionInput transactionInput = new TransactionInput(
                                new BigDecimal("150.00"),
                                "Grocery shopping",
                                Category.GROCERIES,
                                List.of(createdWallet.getId()),
                                null);

                // when
                mockMvc.perform(post("/transactions").contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(transactionInput)))
                                .andExpect(status().isOk())
                                .andExpect(content().string(containsString("Grocery shopping")))
                                .andExpect(content().string(containsString("GROCERIES")))
                                .andExpect(content().string(containsString("150.00")));

                // then
                assertEquals(1, transactionRepository.count());

                // VERIFY
                mockMvc.perform(get("/wallet/id").param("id", walletId.toString())).andExpect(status().isOk())
                                .andExpect(content().string(containsString("John's Main Wallet")));
                mockMvc.perform(get("/transactions")).andExpect(status().isOk())
                                .andExpect(content().string(containsString("Grocery shopping")));

                // UPDATE WALLET
                // given
                ChangeBudgetDto budgetDto = new ChangeBudgetDto(walletId, new BigDecimal("1850.00"));

                // when + then
                mockMvc.perform(put("/wallet/budget").contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(budgetDto)))
                                .andExpect(status().isOk())
                                .andExpect(content().string(containsString("1850.00")));

                // VERIFY TRANSACTION
                mockMvc.perform(get("/transactions")).andExpect(status().isOk())
                                .andExpect(content().string(containsString("Grocery shopping")));

                // CLEANUP
                Transaction createdTransaction = transactionRepository.findAll().get(0);
                mockMvc.perform(delete("/transactions/" + createdTransaction.getId().id().toString()))
                                .andExpect(status().isOk())
                                .andExpect(content().string(containsString("Transaction deleted successfully")));
                mockMvc.perform(delete("/wallet/delete").param("id", walletId.toString())).andExpect(status().isOk())
                                .andExpect(content().string(containsString("success")));
                User createdUser = userRepository.findAll().get(0);
                mockMvc.perform(delete("/users/" + createdUser.getId().id().toString()))
                                .andExpect(status().isNoContent());

                // FINAL VERIFICATION
                assertEquals(0, userRepository.count());
                assertEquals(0, walletRepository.count());
                assertEquals(0, transactionRepository.count());
        }
}