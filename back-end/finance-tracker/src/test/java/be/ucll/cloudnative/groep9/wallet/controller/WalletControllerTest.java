package be.ucll.cloudnative.groep9.wallet.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

import be.ucll.cloudnative.groep9.user.model.UserId;
import be.ucll.cloudnative.groep9.wallet.dto.ChangeBudgetDto;
import be.ucll.cloudnative.groep9.wallet.dto.CreateWalletDto;
import be.ucll.cloudnative.groep9.wallet.dto.CreateWalletInviteDto;
import be.ucll.cloudnative.groep9.wallet.dto.GetWalletDto;
import be.ucll.cloudnative.groep9.wallet.dto.GetWalletInviteDto;
import be.ucll.cloudnative.groep9.wallet.dto.KickUserDto;
import be.ucll.cloudnative.groep9.wallet.dto.WalletResponse;
import be.ucll.cloudnative.groep9.wallet.model.Wallet;
import be.ucll.cloudnative.groep9.wallet.model.WalletId;
import be.ucll.cloudnative.groep9.wallet.model.WalletInvite;
import be.ucll.cloudnative.groep9.wallet.model.WalletInviteId;
import be.ucll.cloudnative.groep9.wallet.service.WalletInviteService;
import be.ucll.cloudnative.groep9.wallet.service.WalletService;

@WebMvcTest(WalletController.class)
public class WalletControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private ObjectMapper objectMapper;

        @MockitoBean
        private WalletService walletService;

        @MockitoBean
        private WalletInviteService walletInviteService;

        private static final String BASE_URL = "/wallet";

        @Test
        @WithMockUser(username = "raf@cloudnative.com")
        void given_existing_walletId_when_getWalletById_then_wallet_is_returned() throws Exception {
                // given
                final var walletId = new WalletId().toString();
                final var userEmail = "raf@cloudnative.com";

                final var expectedDto = new GetWalletDto(
                                walletId,
                                "Travel wallet",
                                new BigDecimal("250.00"),
                                new BigDecimal("2000.00"),
                                List.of(userEmail, "robin@cloudnative.com"),
                                List.of(),
                                userEmail);

                when(walletService.getWalletDtoById(eq(walletId), any(Authentication.class)))
                                .thenReturn(expectedDto);

                // when + then
                mockMvc.perform(get(BASE_URL + "/id")
                                .param("id", walletId))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(walletId))
                                .andExpect(jsonPath("$.name").value("Travel wallet"))
                                .andExpect(jsonPath("$.budget").value(250.00))
                                .andExpect(jsonPath("$.balance").value(2000.00))
                                .andExpect(jsonPath("$.userEmails[0]").value(userEmail))
                                .andExpect(jsonPath("$.ownerUserEmail").value(userEmail))
                                .andExpect(jsonPath("$.transactions").isArray());

                verify(walletService).getWalletDtoById(eq(walletId), any(Authentication.class));
        }

        @Test
        @WithMockUser(username = "raf@cloudnative.com")
        void given_existing_walletId_when_deleteWallet_then_wallet_is_removed() throws Exception {
                // given
                final var walletId = new WalletId().toString();
                final var expectedResponse = new WalletResponse("Wallet deleted successfully", walletId);

                when(walletService.delete(eq(walletId), any(Authentication.class)))
                                .thenReturn(expectedResponse);

                // when + then
                mockMvc.perform(delete(BASE_URL + "/delete")
                                .param("id", walletId)
                                .with(csrf()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.message").value("Wallet deleted successfully"))
                                .andExpect(jsonPath("$.walletId").value(walletId));

                verify(walletService).delete(eq(walletId), any(Authentication.class));
        }

        @Test
        @WithMockUser(username = "raf@cloudnative.com")
        void given_valid_kickUserDto_when_kickUserFromWallet_then_response_is_returned() throws Exception {
                // given
                final var targetEmail = "robin@cloudnative.com";
                final var walletId = new WalletId().toString();

                final var dto = new KickUserDto(walletId, targetEmail);
                final var expectedResponse = new WalletResponse("User kicked successfully", walletId);

                when(walletService.kickUserFromWallet(eq(walletId), eq(targetEmail), any(Authentication.class)))
                                .thenReturn(expectedResponse);

                // when + then
                mockMvc.perform(put(BASE_URL + "/kick")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(dto)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.message").value("User kicked successfully"))
                                .andExpect(jsonPath("$.walletId").value(walletId));

                verify(walletService).kickUserFromWallet(eq(walletId), eq(targetEmail), any(Authentication.class));
        }

        @Test
        @WithMockUser(username = "raf@cloudnative.com")
        void given_valid_budget_dto_when_updateBudget_then_wallet_is_returned() throws Exception {
                // given
                final var updateWallet = new Wallet("Vacation Fund");
                final var walletId = updateWallet.getId();

                final var newBudget = new BigDecimal("750.00");
                final var dto = new ChangeBudgetDto(walletId, newBudget);

                updateWallet.setBudget(newBudget);

                when(walletService.changeBudget(eq(walletId), eq(newBudget), any(Authentication.class)))
                                .thenReturn(updateWallet);

                // when + then
                mockMvc.perform(put(BASE_URL + "/budget")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(dto)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(walletId))
                                .andExpect(jsonPath("$.budget").value(750.00))
                                .andExpect(jsonPath("$.name").value("Vacation Fund"));

                verify(walletService).changeBudget(eq(walletId), eq(newBudget), any(Authentication.class));
        }

        @Test
        @WithMockUser(username = "raf@cloudnative.com")
        void given_valid_dto_when_createWallet_then_wallet_is_created() throws Exception {
                // given
                final var walletName = "Savings";
                final var budget = new BigDecimal("500.00");
                final var balance = new BigDecimal("1000.00");

                final var dto = new CreateWalletDto(walletName, budget, balance);

                final var createdWallet = new Wallet(walletName);
                createdWallet.setBudget(budget);
                createdWallet.setBalance(balance);

                when(walletService.createWallet(any(CreateWalletDto.class), any(Authentication.class)))
                                .thenReturn(createdWallet);

                // when + then
                mockMvc.perform(post(BASE_URL)
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(dto)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").exists())
                                .andExpect(jsonPath("$.name").value(walletName))
                                .andExpect(jsonPath("$.budget").value(500.00))
                                .andExpect(jsonPath("$.balance").value(1000.00));

                verify(walletService).createWallet(any(CreateWalletDto.class), any(Authentication.class));
        }

        @Test
        @WithMockUser(username = "raf@cloudnative.com")
        void given_pending_invites_exist_when_getPendingWalletInvites_then_list_is_returned() throws Exception {
                // given
                final var userEmail = "raf@cloudnative.com";

                final var invite1 = new GetWalletInviteDto(
                                "Shared Savings",
                                userEmail,
                                "robin@cloudnative.com",
                                new WalletId().toString());
                final var invite2 = new GetWalletInviteDto(
                                "Yeet Fund",
                                userEmail,
                                "egor@cloudnative.com",
                                new WalletId().toString());

                // when
                when(walletInviteService.getPendingWalletInvites(userEmail))
                                .thenReturn(List.of(invite1, invite2));

                // then
                mockMvc.perform(get(BASE_URL + "/invites"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$[0].walletName").value("Shared Savings"))
                                .andExpect(jsonPath("$[0].fromUserEmail").value(userEmail));

                verify(walletInviteService).getPendingWalletInvites(userEmail);
        }

        @Test
        @WithMockUser(username = "raf@cloudnative.com")
        void given_valid_dto_when_createWalletInvite_then_invite_is_returned() throws Exception {
                // given
                final var fromUserEmail = "raf@cloudnative.com";
                final var fromUserId = new UserId().toString();
                final var toUserEmail = "robin@cloudnative.com";
                final var toUserId = new UserId().toString();
                final var walletId = new WalletId().toString();

                final var dto = new CreateWalletInviteDto(toUserEmail, walletId);
                final var expectedInvite = new WalletInvite(
                                new WalletId(UUID.fromString(walletId)),
                                new UserId(UUID.fromString(fromUserId)),
                                new UserId(UUID.fromString(toUserId)));

                // when
                when(walletInviteService.createWalletInvite(any(CreateWalletInviteDto.class), eq(fromUserEmail)))
                                .thenReturn(expectedInvite);

                // then
                mockMvc.perform(post(BASE_URL + "/invites")
                                .with(csrf())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(dto)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.walletId").value(walletId.toString()))
                                .andExpect(jsonPath("$.fromUserId").value(fromUserId.toString()))
                                .andExpect(jsonPath("$.toUserId").value(toUserId.toString()));

                verify(walletInviteService).createWalletInvite(any(CreateWalletInviteDto.class), eq(fromUserEmail));
        }

        @Test
        @WithMockUser(username = "raf@cloudnative.com")
        void given_inviteId_when_acceptWalletInvite_then_success_message_returned() throws Exception {
                // given
                final var userEmail = "raf@cloudnative.com";
                final var inviteId = new WalletInviteId().toString();

                // then
                mockMvc.perform(post(BASE_URL + "/invites/{inviteId}/accept", inviteId)
                                .with(csrf()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.message").value("Successfully accepted wallet invite."));

                verify(walletInviteService).acceptWalletInvite(inviteId, userEmail);
        }

        @Test
        @WithMockUser(username = "raf@cloudnative.com")
        void given_inviteId_when_declineWalletInvite_then_success_message_returned() throws Exception {
                // given
                final var userEmail = "raf@cloudnative.com";
                final var inviteId = new WalletInviteId().toString();

                // then
                mockMvc.perform(post(BASE_URL + "/invites/{inviteId}/decline", inviteId)
                                .with(csrf()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.message").value("Successfully denied wallet invite."));

                verify(walletInviteService).declineWalletInvite(inviteId, userEmail);
        }
}