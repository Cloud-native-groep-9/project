"use client";

import { useEffect, useMemo, useState } from "react";
import { Button } from "@/components/ui/button";
import { Card } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import {
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
} from "@/components/ui/alert-dialog";
import { api } from "@/lib/api";

type WalletInvite = {
  walletInviteId: string;
  walletId: string;
  fromUserEmail: string;
  toUserEmail: string;
  status?: "PENDING" | "ACCEPTED" | "DECLINED";
};

type ActionType = "accept" | "decline" | null;

export default function WalletInvitesPage() {
  const [invites, setInvites] = useState<WalletInvite[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const [selectedInvite, setSelectedInvite] = useState<WalletInvite | null>(
    null,
  );
  const [actionType, setActionType] = useState<ActionType>(null);
  const [actionLoading, setActionLoading] = useState(false);

  useEffect(() => {
    const loadInvites = async () => {
      try {
        const result = await api.getMyWalletInvites();
        console.log(result);
        setInvites((result ?? []) as WalletInvite[]);
        setError(null);
      } catch (err: any) {
        setError(err?.message || "Failed to load wallet invites");
      } finally {
        setLoading(false);
      }
    };

    loadInvites();
    const interval = setInterval(loadInvites, 10000);

    return () => clearInterval(interval);
  }, []);

  const openConfirm = (
    invite: WalletInvite,
    type: Exclude<ActionType, null>,
  ) => {
    setSelectedInvite(invite);
    setActionType(type);
  };

  const closeConfirm = () => {
    if (actionLoading) return;
    setSelectedInvite(null);
    setActionType(null);
  };

  const handleConfirm = async () => {
    if (!selectedInvite || !actionType) return;

    try {
      setActionLoading(true);
      setError(null);

      if (actionType === "accept") {
        await api.acceptWalletInvite(selectedInvite.walletInviteId);
      } else {
        await api.declineWalletInvite(selectedInvite.walletInviteId);
      }

      setInvites((prev) =>
        prev.filter((x) => x.walletInviteId !== selectedInvite.walletInviteId),
      );
      closeConfirm();
    } catch (err: any) {
      setError(err?.message || "Failed to process invite action");
    } finally {
      setActionLoading(false);
    }
  };

  const dialogOpen = Boolean(selectedInvite && actionType);

  const confirmTitle = useMemo(() => {
    if (actionType === "accept") return "Accept invitation?";
    if (actionType === "decline") return "Decline invitation?";
    return "";
  }, [actionType]);

  const confirmDescription = useMemo(() => {
    if (!selectedInvite) return "";
    if (actionType === "accept") {
      return `You are about to accept the invite from ${selectedInvite.fromUserEmail}.`;
    }
    if (actionType === "decline") {
      return `You are about to decline the invite from ${selectedInvite.fromUserEmail}.`;
    }
    return "";
  }, [actionType, selectedInvite]);

  if (loading) {
    return (
      <div className="p-6 bg-background min-h-screen">
        <div className="max-w-6xl mx-auto">
          <h1 className="text-3xl font-bold text-foreground mb-4">
            Wallet Invites
          </h1>
          <p className="text-muted-foreground">Loading invites...</p>
        </div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="p-6 bg-background min-h-screen">
        <div className="max-w-6xl mx-auto">
          <h1 className="text-3xl font-bold text-foreground mb-4">
            Wallet Invites
          </h1>
          <p className="text-red-500">{error}</p>
        </div>
      </div>
    );
  }

  if (invites.length === 0) {
    return (
      <div className="p-6 bg-background min-h-screen">
        <div className="max-w-6xl mx-auto">
          <h1 className="text-3xl font-bold text-foreground mb-4">
            Wallet Invites
          </h1>
          <div className="rounded-lg border border-border bg-card p-6 text-muted-foreground">
            No pending invites at the moment.
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="p-6 bg-background min-h-screen">
      <div className="max-w-6xl mx-auto">
        <div className="flex items-center justify-between mb-8">
          <div>
            <h1 className="text-3xl font-bold text-foreground">
              Wallet Invites
            </h1>
            <p className="text-muted-foreground mt-1">
              Review and accept pending wallet invitations
            </p>
          </div>
        </div>

        <div className="grid gap-6 md:grid-cols-2 lg:grid-cols-3">
          {invites.map((invite) => (
            <Card key={invite.walletInviteId} className="p-6">
              <div className="flex items-center justify-between mb-4">
                <h3 className="text-lg font-semibold text-foreground">
                  Wallet invitation
                </h3>
                <Badge variant="secondary">Pending</Badge>
              </div>

              <div className="space-y-2 text-sm text-muted-foreground mb-6">
                <p>Invited by: {invite.fromUserEmail}</p>
                <p>For: {invite.toUserEmail}</p>
              </div>

              <div className="flex gap-3">
                <Button
                  variant="secondary"
                  className="flex-1"
                  onClick={() => openConfirm(invite, "accept")}
                >
                  Accept
                </Button>
                <Button
                  variant="destructive"
                  className="flex-1"
                  onClick={() => openConfirm(invite, "decline")}
                >
                  Decline
                </Button>
              </div>
            </Card>
          ))}
        </div>
      </div>

      <AlertDialog
        open={dialogOpen}
        onOpenChange={(open) => !open && closeConfirm()}
      >
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>{confirmTitle}</AlertDialogTitle>
            <AlertDialogDescription>
              {confirmDescription}
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel disabled={actionLoading}>
              Cancel
            </AlertDialogCancel>
            <AlertDialogAction onClick={handleConfirm} disabled={actionLoading}>
              {actionLoading ? "Processing..." : "Confirm"}
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    </div>
  );
}
