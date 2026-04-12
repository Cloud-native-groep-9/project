package be.ucll.cloudnative.groep9.transaction.controller;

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
import be.ucll.cloudnative.groep9.wallet.model.Wallet;
import be.ucll.cloudnative.groep9.wallet.model.WalletId;
import be.ucll.cloudnative.groep9.wallet.repository.WalletRepository;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
class TransactionControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private ObjectMapper objectMapper;

        @Autowired
        private TransactionRepository transactionRepository;

        @Autowired
        private WalletRepository walletRepository;

        private Transaction t1;
        @SuppressWarnings("unused")
        private Transaction t2;
        private TransactionId id1;
        private UUID randomId;

        @BeforeEach
        void setup() {
                transactionRepository.deleteAll();
                walletRepository.deleteAll();

                t1 = transactionRepository.save(new Transaction(
                                new BigDecimal("100.00"),
                                "Rent payment",
                                Category.RENT,
                                List.of(new WalletId(UUID.randomUUID()))));

                t2 = transactionRepository.save(new Transaction(
                                new BigDecimal("25.50"),
                                "Groceries",
                                Category.GROCERIES,
                                List.of(new WalletId(UUID.randomUUID()))));

                id1 = t1.getId();
                randomId = UUID.randomUUID();
        }

        @Test
        void given_two_transactions_when_getAllTransactions_then_all_are_returned() throws Exception {
                // given
                assertEquals(2, transactionRepository.count());

                // when
                mockMvc.perform(get("/transactions")).andExpect(status().isOk())
                                .andExpect(content().string(containsString("RENT")))
                                .andExpect(content().string(containsString("GROCERIES")));

                // then
                assertEquals(2, transactionRepository.count());
        }

        @Test
        void given_existing_transactionId_when_getById_then_transaction_is_returned() throws Exception {
                // given
                assertEquals(2, transactionRepository.count());

                // when + then
                mockMvc.perform(get("/transactions/" + id1.id()))
                                .andExpect(status().isOk())
                                .andExpect(content().string(containsString("Rent payment")))
                                .andExpect(content().string(containsString("RENT")))
                                .andExpect(content().string(containsString("100.00")));
        }

        @Test
        void given_non_existing_transactionId_when_getById_then_404_is_returned() throws Exception {
                // given
                UUID nonExistingId = randomId;

                // when + then
                mockMvc.perform(get("/transactions/" + nonExistingId)).andExpect(status().isNotFound());
        }

        @Test
        void given_valid_transactionInput_when_createTransaction_then_transaction_is_created() throws Exception {
                // given
                Wallet wallet = walletRepository.save(new Wallet("main"));

                TransactionInput input = new TransactionInput(
                                new BigDecimal("49.99"),
                                "Lunch",
                                Category.EATING_OUT,
                                List.of(wallet.getId()),
                                null);

                // when
                mockMvc.perform(post("/transactions").contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(input)))
                                .andExpect(status().isOk())
                                .andExpect(content().string(containsString("Lunch")))
                                .andExpect(content().string(containsString("EATING_OUT")))
                                .andExpect(content().string(containsString("49.99")));

                // then
                assertEquals(3, transactionRepository.count());
        }

        @Test
        void given_negative_amount_when_createTransaction_then_transaction_amount_and_wallet_balance_is_lowered() throws Exception {
                // given
                Wallet wallet = walletRepository.save(new Wallet("main"));

                TransactionInput input = new TransactionInput(
                                new BigDecimal("-10.00"),
                                "Invalid transaction",
                                Category.OTHER,
                                List.of(wallet.getId()),
                                null);

                // when
                mockMvc.perform(post("/transactions").contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(input)))
                                .andExpect(status().isOk());

                // then
                Wallet updatedWallet = walletRepository.findById(wallet.getId()).orElseThrow();
                assertEquals(new BigDecimal("-10.00"), input.amount());
                assertEquals(new BigDecimal("-10.00"), updatedWallet.getBalance());
        }

        @Test
        void given_missing_amount_when_createTransaction_then_bad_request_is_returned() throws Exception {
                // given
                TransactionInput input = new TransactionInput(
                                null,
                                "Missing amount",
                                Category.OTHER,
                                List.of(new WalletId(UUID.randomUUID())),
                                null);

                // when + then
                mockMvc.perform(post("/transactions").contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(input))).andExpect(status().isBadRequest());
        }

        @Test
        void given_existing_transaction_when_update_then_transaction_is_updated() throws Exception {
                // given
                TransactionInput input = new TransactionInput(
                                new BigDecimal("150.00"),
                                "Updated rent",
                                Category.RENT,
                                List.of(new WalletId(UUID.randomUUID())),
                                id1);

                // when + then
                mockMvc.perform(put("/transactions").contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(input)))
                                .andExpect(status().isOk())
                                .andExpect(content().string(containsString("Updated rent")))
                                .andExpect(content().string(containsString("150.00")))
                                .andExpect(content().string(containsString("RENT")));
        }

        @Test
        void given_missing_transactionId_when_update_then_not_found_is_returned() throws Exception {
                // given
                TransactionInput input = new TransactionInput(
                                new BigDecimal("150.00"),
                                "Updated rent",
                                Category.RENT,
                                List.of(new WalletId(UUID.randomUUID())),
                                null);

                // when + then
                mockMvc.perform(put("/transactions").contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(input))).andExpect(status().isNotFound());
        }

        @Test
        void given_non_existing_transactionId_when_update_then_404_is_returned() throws Exception {
                // given
                TransactionInput input = new TransactionInput(
                                new BigDecimal("150.00"),
                                "Non-existing update",
                                Category.RENT,
                                List.of(new WalletId(UUID.randomUUID())),
                                new TransactionId(randomId));

                // when + then
                mockMvc.perform(put("/transactions").contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(input))).andExpect(status().isNotFound());
        }

        @Test
        void given_existing_transactionId_when_delete_then_transaction_is_removed() throws Exception {
                // given
                assertEquals(2, transactionRepository.count());

                // when
                mockMvc.perform(delete("/transactions/" + id1.id())).andExpect(status().isOk())
                                .andExpect(content().string(containsString("Transaction deleted successfully")));

                // then
                assertEquals(1, transactionRepository.count());
        }

        @Test
        void given_non_existing_transactionId_when_delete_then_404_is_returned() throws Exception {
                // given
                UUID nonExistingId = randomId;

                // when + then
                mockMvc.perform(delete("/transactions/" + nonExistingId)).andExpect(status().isNotFound());
        }
}