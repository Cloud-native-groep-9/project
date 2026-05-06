package be.ucll.cloudnative.groep9.walletInvite.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

import be.ucll.cloudnative.groep9.user.model.UserId;
import be.ucll.cloudnative.groep9.wallet.controller.WalletInviteController;
import be.ucll.cloudnative.groep9.wallet.dto.CreateWalletInviteDto;
import be.ucll.cloudnative.groep9.wallet.dto.GetWalletInviteDto;
import be.ucll.cloudnative.groep9.wallet.model.WalletId;
import be.ucll.cloudnative.groep9.wallet.model.WalletInvite;
import be.ucll.cloudnative.groep9.wallet.model.WalletInviteId;
import be.ucll.cloudnative.groep9.wallet.service.WalletInviteService;

@WebMvcTest(WalletInviteController.class)
public class WalletInviteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private WalletInviteService walletInviteService;

    private static final String BASE_URL = "/wallet/invites";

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
        mockMvc.perform(get(BASE_URL))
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
        mockMvc.perform(post(BASE_URL)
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
        mockMvc.perform(post(BASE_URL + "/{inviteId}/accept", inviteId)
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
        mockMvc.perform(post(BASE_URL + "/{inviteId}/decline", inviteId)
                .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Successfully denied wallet invite."));

        verify(walletInviteService).declineWalletInvite(inviteId, userEmail);
    }
}