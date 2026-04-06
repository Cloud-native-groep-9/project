// package be.ucll.cloudnative.groep9.wallet.controller;

// import static org.hamcrest.Matchers.containsString;
// import static org.junit.jupiter.api.Assertions.assertEquals;
// import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
// import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
// import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
// import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
// import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
// import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
// import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// import java.math.BigDecimal;
// import java.util.UUID;

// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.Test;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
// import org.springframework.boot.test.context.SpringBootTest;
// import org.springframework.http.MediaType;
// import org.springframework.test.context.ActiveProfiles;
// import org.springframework.test.web.servlet.MockMvc;

// import com.fasterxml.jackson.databind.ObjectMapper;

// import be.ucll.cloudnative.groep9.wallet.dto.ChangeBudgetDto;
// import be.ucll.cloudnative.groep9.wallet.dto.CreateWalletDto;
// import be.ucll.cloudnative.groep9.wallet.model.Wallet;
// import be.ucll.cloudnative.groep9.wallet.model.WalletId;
// import be.ucll.cloudnative.groep9.wallet.repository.WalletRepository;

// @SpringBootTest
// @AutoConfigureMockMvc(addFilters = false)
// @ActiveProfiles("test")
// class WalletControllerTest {

//         @Autowired
//         private MockMvc mockMvc;

//         @Autowired
//         private ObjectMapper objectMapper;

//         @Autowired
//         private WalletRepository walletRepository;

//         private Wallet w1;
//         private Wallet w2;
//         private WalletId id1;
//         private WalletId randomId;

//         @BeforeEach
//         void setup() {
//                 walletRepository.deleteAll();

//                 w1 = new Wallet("Main wallet");
//                 w1.setBudget(new BigDecimal("500.00"));
//                 w1 = walletRepository.save(w1);

//                 w2 = new Wallet("Savings wallet");
//                 w2.setBudget(new BigDecimal("1000.00"));
//                 w2 = walletRepository.save(w2);

//                 id1 = w1.getId();
//                 randomId = new WalletId(UUID.randomUUID());
//         }

//         @Test
//         void given_existing_walletId_when_getWalletById_then_wallet_is_returned() throws Exception {
//                 // given
//                 assertEquals(2, walletRepository.count());

//                 // when + then
//                 mockMvc.perform(get("/wallet/id").param("id", id1.id().toString()))
//                                 .andExpect(status().isOk())
//                                 .andExpect(content().string(containsString("Main wallet")))
//                                 .andExpect(content().string(containsString("500.00")));
//         }

//         @Test
//         void given_non_existing_walletId_when_getWalletById_then_404_is_returned() throws Exception {
//                 // given
//                 WalletId nonExistingId = randomId;

//                 // when + then
//                 mockMvc.perform(get("/wallet/id").param("id", nonExistingId.id().toString()))
//                                 .andExpect(status().isNotFound());
//         }

//         @Test
//         void given_valid_wallet_when_createWallet_then_wallet_is_created() throws Exception {
//                 // given
//                 CreateWalletDto dto = new CreateWalletDto("Travel wallet", new BigDecimal("250.00"),
//                                 new BigDecimal("2000.00"));

//                 // when
//                 mockMvc.perform(
//                                 post("/wallet").contentType(MediaType.APPLICATION_JSON)
//                                                 .content(objectMapper.writeValueAsString(dto)))
//                                 .andExpect(status().isOk())
//                                 .andExpect(content().string(containsString("Travel wallet")))
//                                 .andExpect(content().string(containsString("250.00")));

//                 // then
//                 assertEquals(3, walletRepository.count());
//         }

//     @Test
//     void given_blank_name_when_createWallet_then_bad_request_is_returned() throws Exception {
//         // given
//         CreateWalletDto dto = new CreateWalletDto("", new BigDecimal("250.00"));

//         // when + then
//         mockMvc.perform(
//                 post("/wallet").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(dto)))
//                 .andExpect(status().isBadRequest());
//     }

//         @Test
//         void given_negative_budget_when_createWallet_then_bad_request_is_returned() throws Exception {
//                 // given
//                 CreateWalletDto dto = new CreateWalletDto("Invalid wallet", new BigDecimal("-1.00"),
//                                 new BigDecimal("2000.00"));

//                 // when + then
//                 mockMvc.perform(
//                                 post("/wallet").contentType(MediaType.APPLICATION_JSON)
//                                                 .content(objectMapper.writeValueAsString(dto)))
//                                 .andExpect(status().isBadRequest());
//         }

//         @Test
//         void given_missing_budget_when_createWallet_then_bad_request_is_returned() throws Exception {
//                 // given
//                 CreateWalletDto dto = new CreateWalletDto("Wallet without budget", null);

//                 // when + then
//                 mockMvc.perform(
//                                 post("/wallet").contentType(MediaType.APPLICATION_JSON)
//                                                 .content(objectMapper.writeValueAsString(dto)))
//                                 .andExpect(status().isBadRequest());
//         }

//         @Test
//         void given_existing_wallet_when_updateBudget_then_wallet_budget_is_updated() throws Exception {
//                 // given
//                 ChangeBudgetDto dto = new ChangeBudgetDto(
//                                 id1,
//                                 new BigDecimal("750.00"));

//                 // when
//                 mockMvc.perform(put("/wallet/budget")
//                                 .contentType(MediaType.APPLICATION_JSON)
//                                 .content(objectMapper.writeValueAsString(dto)))
//                                 // then
//                                 .andExpect(status().isOk())
//                                 .andExpect(content().string(containsString("Main wallet")))
//                                 .andExpect(content().string(containsString("750.00")));
//         }

//         @Test
//         void given_non_existing_wallet_when_updateBudget_then_404_is_returned() throws Exception {
//                 // given
//                 ChangeBudgetDto dto = new ChangeBudgetDto(randomId, new BigDecimal("750.00"));

//                 // when + then
//                 mockMvc.perform(put("/wallet/budget").contentType(MediaType.APPLICATION_JSON)
//                                 .content(objectMapper.writeValueAsString(dto))).andExpect(status().isNotFound());
//         }

//         @Test
//         void given_missing_walletId_when_updateBudget_then_bad_request_is_returned() throws Exception {
//                 // given
//                 ChangeBudgetDto dto = new ChangeBudgetDto(null, new BigDecimal("750.00"));

//                 // when + then
//                 mockMvc.perform(put("/wallet/budget").contentType(MediaType.APPLICATION_JSON)
//                                 .content(objectMapper.writeValueAsString(dto))).andExpect(status().isBadRequest());
//         }

//         @Test
//         void given_missing_budget_when_updateBudget_then_bad_request_is_returned() throws Exception {
//                 // given
//                 ChangeBudgetDto dto = new ChangeBudgetDto(id1, null);

//                 // when + then
//                 mockMvc.perform(put("/wallet/budget").contentType(MediaType.APPLICATION_JSON)
//                                 .content(objectMapper.writeValueAsString(dto))).andExpect(status().isBadRequest());
//         }

//         @Test
//         void given_existing_walletId_when_deleteWallet_then_wallet_is_removed() throws Exception {
//                 // given
//                 assertEquals(2, walletRepository.count());

//                 // when
//                 mockMvc.perform(delete("/wallet/delete")
//                                 .param("id", id1.id().toString()))
//                                 .andExpect(status().isOk())
//                                 .andExpect(jsonPath("$.message").value("Wallet deleted successfully"))
//                                 .andExpect(jsonPath("$.walletId").exists());

//                 // then
//                 assertEquals(1, walletRepository.count());
//         }

//         @Test
//         void given_non_existing_walletId_when_deleteWallet_then_404_is_returned() throws Exception {
//                 // given
//                 WalletId nonExistingId = randomId;

//                 // when + then
//                 mockMvc.perform(delete("/wallet/delete").param("id", nonExistingId.id().toString()))
//                                 .andExpect(status().isNotFound());
//         }
// }