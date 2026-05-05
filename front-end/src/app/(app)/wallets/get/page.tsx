"use client";

import { useEffect, useState } from "react";
import { useSearchParams } from "next/navigation";
import Link from "next/link";
import { ProtectedRoute } from "@/components/ProtectedRoute";
import { Button } from "@/components/ui/button";
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@/components/ui/card";
import { api } from "@/lib/api";
import { WalletWithBalance, TransactionWithDetails } from "@/lib/types";
import { formatCurrency, formatDateShort } from "@/lib/formatting";
import { Input } from "@/components/ui/input";
import {
  Dialog,
  DialogContent,
  DialogHeader,
  DialogTitle,
  DialogDescription,
  DialogFooter,
  DialogTrigger,
} from "@/components/ui/dialog";
import { toast } from "sonner";
import {
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
  AlertDialogTrigger,
} from "@/components/ui/alert-dialog";
import { useAuth } from "@/context/AuthContext";
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuLabel,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from "@/components/ui/dropdown-menu";
import { Badge } from "@/components/ui/badge";
import { Pencil, Trash2 } from "lucide-react";

type WalletApiResponse = WalletWithBalance & {
  transactionIds?: string[];
};

type TransactionApiResponse = {
  id: string;
  amount: number;
  description: string;
  category: any;
  transactionDate?: string;
  walletIds?: string[];
  type?: "income" | "expense";
};

export default function WalletDetailsPage() {
  return (
    <ProtectedRoute>
      <WalletDetailsContent />
    </ProtectedRoute>
  );
}

function WalletDetailsContent() {
  const params = useSearchParams();
  const walletId = params.get("id");
  const { user } = useAuth();

  const [inviteEmail, setInviteEmail] = useState("");
  const [inviteOpen, setInviteOpen] = useState(false);
  const [kickOpen, setKickOpen] = useState(false);
  const [changeBudgetOpen, setChangeBudgetOpen] = useState(false);
  const [inviting, setInviting] = useState(false);
  const [deleting, setDeleting] = useState(false);
  const [leaving, setLeaving] = useState(false);
  const [kickTargetEmail, setKickTargetEmail] = useState<string | null>(null);
  const [kickingEmail, setKickingEmail] = useState<string | null>(null);
  const [editBudgetValue, setEditBudgetValue] = useState("");
  const [editingBudget, setEditingBudget] = useState(false);
  const [deleteTransactionOpen, setDeleteTransactionOpen] = useState(false);
  const [transactionToDelete, setTransactionToDelete] = useState<string | null>(
    null,
  );
  const [deletingTransaction, setDeletingTransaction] = useState(false);
  const [wallet, setWallet] = useState<WalletWithBalance | null>(null);
  const [transactions, setTransactions] = useState<TransactionWithDetails[]>(
    [],
  );
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (walletId) {
      loadWalletAndTransactions();
    }
  }, [walletId]);

  const loadWalletAndTransactions = async () => {
    try {
      if (!walletId) {
        setError("Missing wallet id");
        setLoading(false);
        return;
      }

      setLoading(true);
      setError(null);

      const walletResult = (await api.getWalletById(
        walletId,
      )) as WalletApiResponse;
      setWallet(walletResult);

      const txResults = (walletResult.transactions ??
        []) as TransactionApiResponse[];

      if (txResults.length === 0) {
        setTransactions([]);
      } else {
        const mappedTransactions: TransactionWithDetails[] = txResults.map(
          (tx) => ({
            id: tx.id,
            amount: Number(tx.amount),
            description: tx.description ?? "",
            category: tx.category,
            type: tx.type,
            dateTransaction: tx.transactionDate,
            walletId: walletId,
          }),
        );

        const sortedTransactions = mappedTransactions.sort((left, right) => {
          const leftTime = left.dateTransaction
            ? new Date(left.dateTransaction).getTime()
            : 0;
          const rightTime = right.dateTransaction
            ? new Date(right.dateTransaction).getTime()
            : 0;
          return rightTime - leftTime;
        });

        setTransactions(sortedTransactions);
      }
    } catch (err: any) {
      setError(err?.message || "Failed to load wallet");
    } finally {
      setLoading(false);
    }
  };

  const handleInviteUser = async (e?: React.FormEvent) => {
    e?.preventDefault();
    if (!walletId) return;

    if (!inviteEmail.trim()) {
      setError("Email is required");
      return;
    }

    try {
      setInviting(true);
      setError(null);

      await api.createWalletInvite({
        walletId,
        toUserEmail: inviteEmail.trim(),
      });

      setInviteEmail("");
      setInviteOpen(false);
    } catch (err: any) {
      setError(err?.message || "Failed to send invite");
    } finally {
      setInviting(false);
    }
  };

  const handleDeleteWallet = async () => {
    try {
      if (!walletId) return;
      setDeleting(true);
      await api.deleteWallet(walletId);
      toast.success("Wallet deleted successfully");
      setTimeout(() => {
        window.location.href = "/wallets";
      }, 500);
    } catch (err: any) {
      toast.error(err?.message || "Failed to delete wallet");
    } finally {
      setDeleting(false);
    }
  };

  const handleLeaveWallet = async () => {
    try {
      if (!walletId) return;
      setLeaving(true);
      await api.leaveWallet(walletId);
      toast.success("Left wallet successfully");
      setTimeout(() => {
        window.location.href = "/wallets";
      }, 500);
    } catch (err: any) {
      toast.error(err?.message || "Failed to leave wallet");
    } finally {
      setLeaving(false);
    }
  };

  const handleChangeBudget = async (e?: React.FormEvent) => {
    e?.preventDefault();
    try {
      if (!walletId) return;
      setEditingBudget(true);
      await api.updateBudget(walletId, Number(editBudgetValue));
      toast.success(`Budget updated to €${editBudgetValue} successfully.`);
      loadWalletAndTransactions();
    } catch (err: any) {
      toast.error(err?.message || "Failed to change budget.");
    } finally {
      setEditingBudget(false);
      setChangeBudgetOpen(false);
    }
  };

  useEffect(() => {
    if (error) {
      toast.error(error);
      setError(null);
    }
  }, [error]);

  const monthlySpent = transactions
    .filter((tx) => {
      if (tx.amount >= 0 || !tx.dateTransaction) return false;

      const date = new Date(tx.dateTransaction);
      const now = new Date();

      return (
        date.getMonth() === now.getMonth() &&
        date.getFullYear() === now.getFullYear()
      );
    })
    .reduce((sum, tx) => sum + Math.abs(tx.amount), 0);

  const spentPercentage =
    wallet && wallet.budget > 0
      ? Math.min((monthlySpent / wallet.budget) * 100, 100)
      : 0;

  if (loading) {
    return (
      <div className="min-h-screen bg-background p-4 sm:p-8 flex items-center justify-center">
        <div className="text-muted-foreground">Loading wallet...</div>
      </div>
    );
  }

  if (!wallet) {
    return (
      <div className="min-h-screen bg-background p-4 sm:p-8 flex items-center justify-center">
        <div className="text-muted-foreground">No wallet found.</div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-background p-6 sm:p-8">
      <div className="max-w-7xl mx-auto">
        <div className="flex justify-between">
          <div className="space-x-2 ">
            <Link href="/wallets">
              <Button className="mb-6">Back to Wallets</Button>
            </Link>

            <Link href={`/transactions/create?id=${walletId}`}>
              <Button variant="outline">Add Transaction</Button>
            </Link>

            <Dialog open={inviteOpen} onOpenChange={setInviteOpen}>
              <DialogTrigger asChild>
                <Button variant="outline">Invite User</Button>
              </DialogTrigger>
              <DialogContent>
                <DialogHeader>
                  <DialogTitle>Invite user to wallet</DialogTitle>
                  <DialogDescription>
                    Enter the email address of the user you want to invite.
                  </DialogDescription>
                </DialogHeader>
                <form onSubmit={handleInviteUser} className="space-y-4">
                  <div className="space-y-2">
                    <label className="text-sm font-medium">Email</label>
                    <Input
                      type="email"
                      placeholder="user@example.com"
                      value={inviteEmail}
                      onChange={(e) => setInviteEmail(e.target.value)}
                      disabled={inviting}
                    />
                  </div>

                  <DialogFooter>
                    <Button
                      variant="outline"
                      onClick={() => setInviteOpen(false)}
                      disabled={inviting}
                    >
                      Cancel
                    </Button>
                    <Button
                      onClick={handleInviteUser}
                      disabled={inviting}
                      type="submit"
                    >
                      {inviting ? "Sending..." : "Send invite"}
                    </Button>
                  </DialogFooter>
                </form>
              </DialogContent>
            </Dialog>
          </div>

          {wallet.ownerUserEmail == user?.email ? (
            <AlertDialog>
              <AlertDialogTrigger asChild>
                <Button variant="destructive">Delete Wallet</Button>
              </AlertDialogTrigger>
              <AlertDialogContent>
                <AlertDialogHeader>
                  <AlertDialogTitle>Delete wallet?</AlertDialogTitle>
                  <AlertDialogDescription>
                    This action cannot be undone. The wallet will be permanently
                    deleted.
                  </AlertDialogDescription>
                </AlertDialogHeader>
                <AlertDialogFooter>
                  <AlertDialogCancel>Cancel</AlertDialogCancel>
                  <AlertDialogAction
                    onClick={handleDeleteWallet}
                    disabled={deleting}
                  >
                    {deleting ? "Deleting..." : "Delete"}
                  </AlertDialogAction>
                </AlertDialogFooter>
              </AlertDialogContent>
            </AlertDialog>
          ) : (
            <AlertDialog>
              <AlertDialogTrigger asChild>
                <Button variant="destructive">Leave Wallet</Button>
              </AlertDialogTrigger>
              <AlertDialogContent>
                <AlertDialogHeader>
                  <AlertDialogTitle>Leave wallet?</AlertDialogTitle>
                  <AlertDialogDescription>
                    This action cannot be undone. You will lose access to this
                    wallet.
                  </AlertDialogDescription>
                </AlertDialogHeader>
                <AlertDialogFooter>
                  <AlertDialogCancel>Cancel</AlertDialogCancel>
                  <AlertDialogAction
                    onClick={handleLeaveWallet}
                    disabled={leaving}
                  >
                    {leaving ? "Leaving..." : "Leave"}
                  </AlertDialogAction>
                </AlertDialogFooter>
              </AlertDialogContent>
            </AlertDialog>
          )}
        </div>

        <div className="grid gap-6">
          <Card className="p-5">
            <div className="flex flex-col gap-4">
              <div className="flex items-start justify-between gap-4">
                <div>
                  <h3 className="text-lg font-semibold text-foreground">
                    {wallet.name}
                  </h3>
                </div>

                <DropdownMenu>
                  <DropdownMenuTrigger asChild>
                    <Button variant="outline">Show wallet users</Button>
                  </DropdownMenuTrigger>
                  <DropdownMenuContent align="end" className="w-72">
                    <DropdownMenuLabel>Wallet users</DropdownMenuLabel>
                    <DropdownMenuSeparator />
                    {(wallet.userEmails?.length ?? 0) === 0 ? (
                      <DropdownMenuItem disabled>
                        No users found
                      </DropdownMenuItem>
                    ) : (
                      wallet.userEmails!.map((email) => (
                        <DropdownMenuItem
                          key={email}
                          className="flex items-center justify-between gap-2"
                        >
                          <span className="truncate">{email}</span>
                          {email === wallet.ownerUserEmail && (
                            <Badge
                              variant="secondary"
                              className="h-5 px-2 text-[10px] bg-black text-white uppercase tracking-wide"
                            >
                              owner
                            </Badge>
                          )}
                          {user?.email == wallet.ownerUserEmail &&
                            email != wallet.ownerUserEmail && (
                              <Badge
                                asChild
                                variant="destructive"
                                className="h-5 px-2 text-[10px] uppercase"
                              >
                                <button
                                  type="button"
                                  onClick={(e) => {
                                    e.stopPropagation();
                                    setKickTargetEmail(email);
                                    setKickOpen(true);
                                  }}
                                  disabled={kickingEmail === email}
                                  className="flex items-center justify-center"
                                >
                                  {kickingEmail === email
                                    ? "Removing…"
                                    : "KICK"}
                                </button>
                              </Badge>
                            )}
                        </DropdownMenuItem>
                      ))
                    )}
                  </DropdownMenuContent>
                </DropdownMenu>

                <AlertDialog
                  open={kickOpen}
                  onOpenChange={(open) => {
                    setKickOpen(open);
                    if (!open) setKickTargetEmail(null);
                  }}
                >
                  <AlertDialogContent>
                    <AlertDialogHeader>
                      <AlertDialogTitle>Remove user?</AlertDialogTitle>
                      <AlertDialogDescription>
                        Are you sure you want to remove{" "}
                        <strong>{kickTargetEmail}</strong> from this wallet?
                      </AlertDialogDescription>
                    </AlertDialogHeader>

                    <AlertDialogFooter>
                      <AlertDialogCancel
                        onClick={() => {
                          setKickTargetEmail(null);
                          setKickOpen(false);
                        }}
                      >
                        Cancel
                      </AlertDialogCancel>
                      <AlertDialogAction
                        onClick={async () => {
                          if (!kickTargetEmail || !walletId) return;
                          setKickingEmail(kickTargetEmail);
                          try {
                            await api.kickUserFromWallet(
                              walletId,
                              kickTargetEmail,
                            );
                            const updated = (await api.getWalletById(
                              walletId,
                            )) as WalletApiResponse;
                            setWallet(updated);
                            toast.success(`${kickTargetEmail} removed`);
                            setKickOpen(false);
                          } catch (err: any) {
                            toast.error(
                              err?.message || "Failed to remove user",
                            );
                          } finally {
                            setKickingEmail(null);
                            setKickTargetEmail(null);
                          }
                        }}
                        disabled={!!kickingEmail}
                      >
                        {kickingEmail ? "Removing..." : "Remove"}
                      </AlertDialogAction>
                    </AlertDialogFooter>
                  </AlertDialogContent>
                </AlertDialog>
              </div>

              <div className="grid gap-3 sm:grid-cols-3">
                <div className="rounded-lg border border-border bg-secondary/20 p-4">
                  <p className="text-xs uppercase tracking-wide text-muted-foreground">
                    Budget
                  </p>
                  <div className="flex justify-between">
                    <p className="mt-1 text-lg font-semibold text-foreground">
                      {formatCurrency(wallet.budget)}
                    </p>
                    <Button
                      className="w-8 h-8"
                      onClick={() => {
                        setChangeBudgetOpen(!changeBudgetOpen);
                      }}
                    >
                      <Pencil />
                    </Button>
                  </div>
                </div>

                <Dialog
                  open={changeBudgetOpen}
                  onOpenChange={(open) => {
                    setChangeBudgetOpen(open);
                    if (open) setEditBudgetValue(String(wallet.budget));
                  }}
                >
                  <DialogContent>
                    <DialogHeader>
                      <DialogTitle>Change budget</DialogTitle>
                      <DialogDescription>
                        Update the maximum amount you want to spend from this
                        wallet.
                      </DialogDescription>
                    </DialogHeader>

                    <form onSubmit={handleChangeBudget} className="space-y-4">
                      <div className="space-y-2">
                        <label className="text-sm font-medium">Budget</label>
                        <Input
                          type="number"
                          min="0"
                          step="0.01"
                          value={editBudgetValue}
                          onChange={(e) => setEditBudgetValue(e.target.value)}
                          disabled={editingBudget}
                        />
                      </div>

                      <DialogFooter>
                        <Button
                          type="button"
                          variant="outline"
                          onClick={() => setChangeBudgetOpen(false)}
                          disabled={editingBudget}
                        >
                          Cancel
                        </Button>
                        <Button type="submit" disabled={editingBudget}>
                          {editingBudget ? "Saving..." : "Save budget"}
                        </Button>
                      </DialogFooter>
                    </form>
                  </DialogContent>
                </Dialog>

                <div className="rounded-lg border border-border bg-secondary/20 p-4">
                  <p className="text-xs uppercase tracking-wide text-muted-foreground">
                    Balance
                  </p>
                  <p className="mt-1 text-lg font-semibold text-foreground">
                    {formatCurrency(wallet.balance ?? 0)}
                  </p>
                </div>

                <div className="rounded-lg border border-border bg-secondary/20 p-4">
                  <p className="text-xs uppercase tracking-wide text-muted-foreground">
                    Spent this month
                  </p>
                  <p className="mt-1 text-lg font-semibold text-foreground">
                    {formatCurrency(monthlySpent)}
                  </p>
                </div>
              </div>

              <div>
                <div className="flex items-center justify-between text-xs text-muted-foreground mb-2">
                  <span>Budget used this month</span>
                  <span>{spentPercentage.toFixed(0)}%</span>
                </div>
                <div className="w-full bg-secondary rounded-full h-2">
                  <div
                    className="h-2 rounded-full bg-primary transition-all"
                    style={{ width: `${spentPercentage}%` }}
                  />
                </div>
              </div>
            </div>
          </Card>

          <Card>
            <CardHeader>
              <CardTitle>Recent Transactions</CardTitle>
            </CardHeader>
            <CardContent>
              {transactions.length === 0 ? (
                <p className="text-muted-foreground">No transactions yet.</p>
              ) : (
                <div className="space-y-4">
                  {transactions.map((transaction) => (
                    <div
                      key={transaction.id}
                      className="flex items-center justify-between border-b border-border pb-3 last:border-0"
                    >
                      <div>
                        <p className="font-medium">{transaction.description}</p>
                        <p className="text-sm text-muted-foreground">
                          {String(transaction.category ?? "-")} •{" "}
                          {transaction.dateTransaction
                            ? formatDateShort(transaction.dateTransaction)
                            : "-"}
                        </p>
                      </div>
                      <div className="flex items-center gap-x-2">
                        <div
                          className={`font-semibold ${transaction.amount > 0 ? "text-green-600" : "text-red-600"}`}
                        >
                          {transaction.amount < 0 ? "-" : ""}
                          {formatCurrency(Math.abs(transaction.amount))}
                        </div>
                        <div>
                          <Button
                            type="button"
                            variant="ghost"
                            size="icon"
                            className="h-8 w-8 text-muted-foreground hover:text-red-600 hover:bg-red-50"
                            onClick={() => {
                              setTransactionToDelete(transaction.id);
                              setDeleteTransactionOpen(true);
                            }}
                          >
                            <Trash2 />
                          </Button>
                        </div>
                      </div>
                    </div>
                  ))}
                </div>
              )}
              <AlertDialog
                open={deleteTransactionOpen}
                onOpenChange={(open) => {
                  setDeleteTransactionOpen(open);
                  if (!open) setTransactionToDelete(null);
                }}
              >
                <AlertDialogContent>
                  <AlertDialogHeader>
                    <AlertDialogTitle>Delete transaction?</AlertDialogTitle>
                    <AlertDialogDescription>
                      This action cannot be undone. The transaction will be
                      permanently removed.
                    </AlertDialogDescription>
                  </AlertDialogHeader>

                  <AlertDialogFooter>
                    <AlertDialogCancel
                      onClick={() => {
                        setTransactionToDelete(null);
                        setDeleteTransactionOpen(false);
                      }}
                    >
                      Cancel
                    </AlertDialogCancel>

                    <AlertDialogAction
                      onClick={async () => {
                        if (!transactionToDelete) return;
                        setDeletingTransaction(true);
                        try {
                          await api.deleteTransaction(transactionToDelete);
                          await loadWalletAndTransactions();
                          toast.success("Transaction deleted successfully");
                          setDeleteTransactionOpen(false);
                        } catch (err: any) {
                          toast.error(
                            err?.message || "Failed to delete transaction",
                          );
                        } finally {
                          setDeletingTransaction(false);
                          setTransactionToDelete(null);
                        }
                      }}
                      disabled={deletingTransaction}
                    >
                      {deletingTransaction ? "Deleting..." : "Delete"}
                    </AlertDialogAction>
                  </AlertDialogFooter>
                </AlertDialogContent>
              </AlertDialog>
            </CardContent>
          </Card>
        </div>
      </div>
    </div>
  );
}
