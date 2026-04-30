"use client";

import { useEffect, useState } from "react";
import { Button } from "@/components/ui/button";
import { Card } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { api } from "@/lib/api";

type WalletInvite = {
  walletId: string;
  fromUserEmail: string;
  toUserEmail: string;
};

export default function WalletInvitesPage() {
  const [invites, setInvites] = useState<WalletInvite[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    setLoading(true);

    const loadInvites = async () => {
      try {
        setError(null);

        const result = await api.getMyWalletInvites();
        setInvites((result ?? []) as WalletInvite[]);
      } catch (err: any) {
        setError(err?.message || "Failed to load wallet invites");
      } finally {
        setLoading(false);
      }
    };

    loadInvites();

    const interval = setInterval(loadInvites, 10000);

    return () => {
      clearInterval(interval);
    };
  }, []);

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
            <Card
              key={`${invite.walletId}-${invite.fromUserEmail}-${invite.toUserEmail}`}
              className="p-6"
            >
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
                <Button variant="secondary" className="flex-1">
                  Accept
                </Button>
                <Button variant="destructive" className="flex-1">
                  Decline
                </Button>
              </div>
            </Card>
          ))}
        </div>
      </div>
    </div>
  );
}
