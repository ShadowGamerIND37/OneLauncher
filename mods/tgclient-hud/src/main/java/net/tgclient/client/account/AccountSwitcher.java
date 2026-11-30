package net.tgclient.client.account;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ForkJoinPool;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.client.TgClientCoreClient;
import net.tgclient.core.account.AccountOperations;
import net.tgclient.core.account.AccountSwitchGuard;
import net.tgclient.core.account.LauncherAccounts;
import net.tgclient.core.account.LocalAuthStore;
import net.tgclient.core.session.HudSession;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_4185;
import net.minecraft.class_437;

@Environment(EnvType.CLIENT)
public final class AccountSwitcher extends AccountScreenBase {
   private final class_437 parent;
   private LauncherAccounts broker;
   private List<LauncherAccounts.Account> accounts = List.of();
   private String status = "TgClient accounts — loading";
   private boolean busy = true;
   private boolean identityInstalled;
   private int page;
   private final AccountOperations operations;

   private AccountSwitcher(class_437 parent) {
      super(class_2561.method_43470("TgClient accounts"));
      this.parent = parent;
      this.operations = new AccountOperations(ForkJoinPool.commonPool(), (task) -> class_310.method_1551().execute(task), this::operationFailed);
   }

   public static void open(class_437 parent) {
      class_310 client = class_310.method_1551();
      AccountSwitcher screen = new AccountSwitcher(parent);
      VersionAccountServices.showScreen(client, screen);
      screen.load();
   }

   private void load() {
      class_310 var2 = this.field_22787;
      if (var2 instanceof AccountIdentity identity) {
         if (identity.tgclient$isDisconnected()) {
            this.operations.submit(() -> {
               try {
                  LauncherAccounts connection = LauncherAccounts.fromEnvironment();
                  List<LauncherAccounts.Account> available = connection.list();
                  this.field_22787.execute(() -> {
                     if (!this.operations.isClosed()) {
                        this.broker = connection;
                        this.accounts = available;
                        this.busy = false;
                        this.status = "Choose a saved launcher account";
                        this.method_41843();
                     }
                  });
               } catch (Exception bridgeMissing) {
                  try {
                     List<LauncherAccounts.Account> local = LocalAuthStore.listAccounts();
                     this.field_22787.execute(() -> {
                        if (!this.operations.isClosed()) {
                           if (local.isEmpty()) {
                              this.fail("No saved accounts found — sign in once via TG Launcher");
                           } else {
                              this.accounts = local;
                              this.busy = false;
                              this.status = "Choose a saved account (local launcher file)";
                              this.method_41843();
                           }
                        }
                     });
                  } catch (Exception var3) {
                     this.field_22787.execute(() -> this.fail("No saved accounts found — sign in once via TG Launcher"));
                  }
               }

            }, false);
            return;
         }
      }

      this.busy = false;
      this.status = "Disconnect from the world or server before switching";
      this.method_41843();
   }

   protected void method_25426() {
      int rows = this.accountRows();
      int buttonWidth = this.panelWidth() - 24;
      int x = (this.field_22789 - buttonWidth) / 2;
      int y = this.panelTop() + 42;
      this.closeButton();
      this.page = Math.min(this.page, Math.max(0, (this.accounts.size() - 1) / rows));
      class_4185 heading = this.accountButton(class_2561.method_43470(this.status), (buttonx) -> {
      }, x, y, buttonWidth, 24);
      heading.field_22763 = false;

      for(int index = this.page * rows; index < Math.min(this.accounts.size(), this.page * rows + rows); ++index) {
         LauncherAccounts.Account account = (LauncherAccounts.Account)this.accounts.get(index);
         String var10001 = account.username;
         class_4185 button = this.accountButton(class_2561.method_43470(var10001 + ("OFFLINE".equals(account.accountType) ? " (Local)" : "")), (ignored) -> this.select(account), x, y + 30 + index % rows * 25, buttonWidth, 22);
         button.field_22763 = !this.busy;
      }

      if (this.accounts.size() > rows) {
         class_4185 next = this.accountButton(class_2561.method_43470("Next accounts"), (buttonx) -> {
            this.page = (this.page + 1) % ((this.accounts.size() + rows - 1) / rows);
            this.method_41843();
         }, x, y + 30 + rows * 25, (buttonWidth - 8) / 2, 20);
         next.field_22763 = !this.busy;
      }

   }

   private void select(LauncherAccounts.Account account) {
      if (!this.busy) {
         class_310 var3 = this.field_22787;
         if (var3 instanceof AccountIdentity) {
            AccountIdentity identity = (AccountIdentity)var3;
            if (identity.tgclient$isDisconnected()) {
               this.busy = true;
               this.identityInstalled = false;
               this.status = "Authorizing selected account…";
               this.method_41843();
               this.operations.submit(() -> {
                  HudSession replacement = null;
                  AccountIdentity.Prepared pending = null;
                  LauncherAccounts.Grant selected = null;

                  try {
                     selected = this.broker != null ? this.broker.select(account) : LocalAuthStore.grantFor(account);
                     if (this.operations.isClosed()) {
                        if (this.broker != null) {
                           this.broker.cancel(selected);
                        }

                        return;
                     }

                     pending = identity.tgclient$prepareIdentity(selected);
                     replacement = HudSession.guest(selected.apiBaseUrl, UUID.fromString(selected.uuid));
                     final LauncherAccounts.Grant selectedF = selected;
final AccountIdentity.Prepared pendingF = pending;
final HudSession replacementF = replacement;
this.field_22787.execute(() -> {
                        if (!this.operations.isClosed() && VersionAccountServices.currentScreen(this.field_22787) == this && identity.tgclient$isDisconnected() && selectedF.expiresAt > Instant.now().getEpochSecond()) {
                           try {
                              AccountSwitchGuard.commit(identity.tgclient$isDisconnected(), VersionAccountServices.currentScreen(this.field_22787) == this, selectedF.expiresAt, () -> {
                                 if (this.broker != null) {
                                    this.broker.installLocalIdentity(selectedF, () -> {
                                       pendingF.commit();
                                       TgClientCoreClient.replaceAccountSession(replacementF);
                                    });
                                 } else {
                                    pendingF.commit();
                                    TgClientCoreClient.replaceAccountSession(replacementF);
                                 }
                              });
                              if (this.broker != null) {
                                 this.status = "Switched — guest HUD; restoring cosmetics…";
                                 this.identityInstalled = true;
                                 this.method_41843();
                                 this.completeHud(selectedF, replacementF);
                              } else {
                                 this.identityInstalled = true;
                                 this.fail("Switched to " + selectedF.username + " (local account file) — guest HUD, no backend");
                              }
                           } catch (RuntimeException var9) {
                              replacementF.clear();
                              this.cancel(selectedF);
                              this.fail("Account installation failed — remain disconnected");
                           } finally {
                              pendingF.close();
                           }

                        } else {
                           replacementF.clear();
                           pendingF.close();
                           this.cancel(selectedF);
                           this.fail("Switch cancelled — stay disconnected and try again");
                        }
                     });
                  } catch (LinkageError | Exception rejected) {
                     if (selected != null && this.broker != null) {
                        this.cancel(selected);
                     }

                     if (pending != null) {
                        pending.close();
                     }

                     if (replacement != null) {
                        replacement.clear();
                     }

                     this.field_22787.execute(() -> this.fail(LauncherAccounts.switchFailureMessage(rejected)));
                  }

               }, false);
               return;
            }
         }
      }

   }

   private void cancel(LauncherAccounts.Grant grant) {
      if (this.broker == null) {
         return;
      }

      this.operations.submit(() -> {
         try {
            this.broker.cancel(grant);
         } catch (Exception unavailable) {
            throw new IllegalStateException("Cancellation failed; the unacknowledged ticket will expire", unavailable);
         }
      }, true);
   }

   private void completeHud(LauncherAccounts.Grant grant, HudSession guest) {
      this.operations.submit(() -> {
         HudSession authenticated = null;
         String outcome = "Switched to " + grant.username + " — cosmetics unavailable";

         try {
            LauncherAccounts.HudGrant hud = this.broker.commit(grant);
            if ("bootstrap".equals(hud.state)) {
               authenticated = HudSession.forAccount(hud.apiBaseUrl, hud.bootstrapToken, UUID.fromString(grant.uuid));
               outcome = authenticated.canEquipOwn() ? "Switched to " + grant.username : "Switched — guest cosmetics (no equip)";
            } else if ("signedOut".equals(hud.reason)) {
               outcome = "Switched — guest cosmetics (no equip)";
            }
         } catch (Exception var7) {
         }

         final HudSession authenticatedF = authenticated;
final String outcomeF = outcome;
this.field_22787.execute(() -> {
            if (!TgClientCoreClient.usesAccountSession(guest)) {
               if (authenticatedF != null) {
                  authenticatedF.clear();
               }

            } else {
               if (authenticatedF != null) {
                  if (this.operations.isClosed() || VersionAccountServices.currentScreen(this.field_22787) != this || !((AccountIdentity)this.field_22787).tgclient$isDisconnected() || !authenticatedF.matchesAccount(this.field_22787.method_1548().method_44717())) {
                     authenticatedF.clear();
                     this.fail("Switched — cosmetics unavailable until disconnected");
                     return;
                  }

                  TgClientCoreClient.replaceAccountSession(authenticatedF);
               }

               this.fail(outcomeF);
            }
         });
      }, false);
   }

   private void fail(String message) {
      if (!this.operations.isClosed()) {
         this.busy = false;
         this.status = message;
         this.method_41843();
      }
   }

   public boolean method_25422() {
      return true;
   }

   public void method_25419() {
      this.operations.close();
      VersionAccountServices.showScreen(this.field_22787, this.parent);
   }

   public void method_25432() {
      this.operations.close();
      super.method_25432();
   }

   private void operationFailed(Throwable failure) {
      TgClientCoreClient.LOGGER.warn("Account operation failed ({})", failure.getClass().getSimpleName());
      if (!this.operations.isClosed() && class_310.method_1551().method_18854()) {
         this.fail("Account operation failed — check the launcher");
      }

   }
}
