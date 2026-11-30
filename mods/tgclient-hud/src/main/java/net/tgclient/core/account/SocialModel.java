package net.tgclient.core.account;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

public final class SocialModel implements AutoCloseable {
   private final Transport transport;
   private final Executor worker;
   private final Executor ui;
   private volatile boolean closed;
   private boolean busy;
   private String busyOperation;
   private String queuedSend;
   private String queuedFriendship;
   private long nextPoll;
   private int generation;
   public int revision;
   public String status = "Loading friends…";
   public String owner = "";
   public String selected;
   public String peerName = "";
   public String peerRead = "0";
   public String cursor;
   public boolean older;
   public String through;
   public String readThrough;
   public String sentText;
   public boolean sessionExpired;
   public final List<JsonObject> friends = new ArrayList();
   public final List<JsonObject> messages = new ArrayList();
   public final List<JsonObject> results = new ArrayList();
   private String retryText;
   private String retryId;
   private String deltaCursor;
   private String serverRevision;
   private boolean waiting;
   private boolean dirty;
   private boolean moreMessages;
   private long reconnectAt;
   private int failures;
   public int unread;
   public int invitations;
   public String nextCursor = "";

   public SocialModel(Transport transport, Executor worker, Executor ui) {
      this.transport = transport;
      this.worker = worker;
      this.ui = ui;
   }

   public static JsonObject operation(String name, String... fields) {
      JsonObject request = new JsonObject();
      request.addProperty("operation", name);

      for(int i = 0; i < fields.length; i += 2) {
         if (fields[i + 1] != null) {
            request.addProperty(fields[i], fields[i + 1]);
         }
      }

      return request;
   }

   public static String text(JsonObject object, String key) {
      JsonElement value = object.get(key);
      return value != null && !value.isJsonNull() ? value.getAsString() : "";
   }

   public static String name(JsonObject user) {
      String email = text(user, "email");
      if (!email.isEmpty()) {
         return email;
      } else {
         String name = text(user, "name");
         return name.isEmpty() ? "Friend" : name;
      }
   }

   public static String trimMessage(String value) {
      int start = 0;

      int end;
      for(end = value.length(); start < end && messageWhitespace(value.codePointAt(start)); start += Character.charCount(value.codePointAt(start))) {
      }

      while(end > start && messageWhitespace(value.codePointBefore(end))) {
         end -= Character.charCount(value.codePointBefore(end));
      }

      return value.substring(start, end);
   }

   private static boolean messageWhitespace(int c) {
      return c >= 9 && c <= 13 || c == 32 || c == 160 || c == 5760 || c >= 8192 && c <= 8202 || c == 8232 || c == 8233 || c == 8239 || c == 8287 || c == 12288 || c == 65279;
   }

   public static boolean validMessage(String value) {
      String text = trimMessage(value);
      if (!text.isEmpty() && text.codePointCount(0, text.length()) <= 500) {
         int c;
         for(int i = 0; i < text.length(); i += Character.charCount(c)) {
            c = text.codePointAt(i);
            if (c >= 55296 && c <= 57343 || c < 32 && c != 9 && c != 10 && c != 13) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public static String limitDraft(String value) {
      String trimmed = trimMessage(value);
      if (trimmed.codePointCount(0, trimmed.length()) <= 500) {
         return value;
      } else {
         int start = value.indexOf(trimmed);
         return value.substring(0, start + trimmed.offsetByCodePoints(0, 500));
      }
   }

   private void replace(List<JsonObject> target, JsonArray array) {
      target.clear();

      for(JsonElement value : array) {
         target.add(value.getAsJsonObject());
      }

   }

   private void request(JsonObject request, Consumer<JsonObject> success) {
      if (!this.closed && !this.busy && !this.sessionExpired) {
         this.busy = true;
         this.busyOperation = text(request, "operation");
         this.status = "Working…";
         ++this.revision;
         int epoch = this.generation;
         this.worker.execute(() -> {
            if (!this.closed) {
               try {
                  JsonObject response = this.transport.request(request);
                  this.ui.execute(() -> {
                     if (!this.closed && this.generation == epoch) {
                        this.busy = false;
                        this.busyOperation = null;
                        this.status = "Connected";

                        try {
                           success.accept(response);
                        } catch (RuntimeException var5) {
                           this.friends.clear();
                           this.messages.clear();
                           this.results.clear();
                           this.through = null;
                           this.deltaCursor = null;
                           this.status = "Invalid response — reopen chat to retry";
                        }

                        ++this.revision;
                     }
                  });
               } catch (Exception rejected) {
                  this.ui.execute(() -> {
                     if (!this.closed && this.generation == epoch) {
                        this.busy = false;
                        this.busyOperation = null;
                        this.through = null;
                        this.status = "Unavailable — check launcher login";
                        if (rejected instanceof LauncherAccounts.SocialSessionExpired) {
                           boolean hadIdentity = !this.owner.isEmpty();
                           this.close();
                           this.sessionExpired = true;
                           this.status = hadIdentity ? "Login changed — restart Minecraft to reconnect" : "Sign in to TgClient, then restart Minecraft";
                        }

                        ++this.revision;
                     }
                  });
               }

            }
         });
      }
   }

   public boolean busy() {
      return this.busy;
   }

   public void tick() {
      if (!this.closed && !this.sessionExpired) {
         if (!this.busy && this.queuedSend != null) {
            String value = this.queuedSend;
            String friendship = this.queuedFriendship;
            this.queuedSend = null;
            this.queuedFriendship = null;
            if (friendship.equals(this.selected)) {
               this.send(value);
            }
         }

         if (!this.busy && this.moreMessages) {
            this.moreMessages = false;
            this.refresh();
         } else if (!this.busy && this.dirty) {
            this.dirty = false;
            this.refreshSnapshot();
         }

         if (!this.waiting && !this.busy && !this.moreMessages && !this.dirty && this.queuedSend == null && System.currentTimeMillis() >= this.reconnectAt) {
            this.waitForUpdates();
         }

      }
   }

   private void refreshSnapshot() {
      this.request(operation("friends", "cursor", this.cursor), (response) -> {
         String identity = text(response, "friendCode");
         if (!this.owner.isEmpty() && !this.owner.equals(identity)) {
            this.close();
         } else {
            this.owner = identity;
            this.replace(this.friends, response.getAsJsonArray("items"));
            this.nextCursor = text(response, "nextCursor");
            if (this.selected != null && this.cursor == null && this.nextCursor.isEmpty()) {
               boolean accepted = false;

               for(JsonObject friend : this.friends) {
                  if (this.selected.equals(text(friend, "id")) && "ACCEPTED".equals(text(friend, "status"))) {
                     accepted = true;
                  }
               }

               if (!accepted) {
                  this.selected = null;
                  this.peerName = "";
                  this.messages.clear();
                  this.deltaCursor = null;
                  this.through = null;
                  this.readThrough = null;
                  this.retryId = null;
                  this.retryText = null;
                  this.queuedSend = null;
                  this.queuedFriendship = null;
               }
            }

            this.request(operation("summary"), (summary) -> {
               this.unread = summary.get("unread").getAsInt();
               this.invitations = summary.get("invitations").getAsInt();
               if (this.selected != null) {
                  this.refresh();
               }

            });
         }
      });
   }

   private void waitForUpdates() {
      this.waiting = true;
      int epoch = this.generation;
      this.worker.execute(() -> {
         if (!this.closed) {
            try {
               JsonObject response = this.transport.request(operation("updates", "since", this.serverRevision));
               if (!text(response, "revision").matches("[0-9]{1,30}") || !response.has("changed")) {
                  throw new IllegalArgumentException("Invalid update response");
               }

               String nextRevision = text(response, "revision");
               boolean changed = response.get("changed").getAsBoolean();
               this.ui.execute(() -> {
                  if (!this.closed && epoch == this.generation) {
                     this.waiting = false;
                     this.serverRevision = nextRevision;
                     this.failures = 0;
                     if (changed || System.currentTimeMillis() >= this.nextPoll) {
                        this.dirty = true;
                        this.nextPoll = System.currentTimeMillis() + 30000L;
                     }

                  }
               });
            } catch (Exception failure) {
               this.ui.execute(() -> {
                  if (!this.closed && epoch == this.generation) {
                     this.waiting = false;
                     this.reconnectAt = System.currentTimeMillis() + Math.min(30000L, 2000L << Math.min(this.failures++, 4));
                     if (failure instanceof LauncherAccounts.SocialSessionExpired) {
                        boolean hadIdentity = !this.owner.isEmpty();
                        this.close();
                        this.sessionExpired = true;
                        this.status = hadIdentity ? "Login changed — restart Minecraft to reconnect" : "Sign in to TgClient, then restart Minecraft";
                        ++this.revision;
                     } else if (failure instanceof IllegalStateException) {
                        this.close();
                        this.sessionExpired = true;
                        this.status = "Launch Minecraft from TgClient to use chat";
                        ++this.revision;
                     } else {
                        this.status = "Connection unavailable — reconnecting…";
                        ++this.revision;
                     }

                  }
               });
            }

         }
      });
   }

   public void refresh() {
      if (!this.busy && !this.closed) {
         this.nextPoll = System.currentTimeMillis() + 30000L;
         if (this.selected == null) {
            this.request(operation("friends", "cursor", this.cursor), (response) -> {
               String identity = text(response, "friendCode");
               if (!this.owner.isEmpty() && !this.owner.equals(identity)) {
                  this.close();
               } else {
                  this.owner = identity;
                  this.replace(this.friends, response.getAsJsonArray("items"));
                  this.nextCursor = text(response, "nextCursor");
               }
            });
         } else {
            boolean initial = this.deltaCursor == null;
            this.request(operation("messages", "friendshipId", this.selected, "after", this.deltaCursor), (response) -> {
               for(JsonElement value : response.getAsJsonArray("items")) {
                  JsonObject message = value.getAsJsonObject();
                  boolean exists = false;

                  for(JsonObject existing : this.messages) {
                     if (text(existing, "id").equals(text(message, "id"))) {
                        exists = true;
                        break;
                     }
                  }

                  if (!exists) {
                     this.messages.add(message);
                  }

                  this.deltaCursor = text(message, "id");
               }

               if (this.deltaCursor == null) {
                  this.deltaCursor = "0";
               }

               this.sortMessages();
               if (initial) {
                  this.older = response.get("hasMore").getAsBoolean();
               } else if (response.get("hasMore").getAsBoolean()) {
                  this.moreMessages = true;
               }

               this.peerRead = text(response, "peerRead");
               this.through = "0".equals(this.deltaCursor) ? null : this.deltaCursor;
            });
         }

      }
   }

   public void nextFriends() {
      if (!this.busy) {
         this.cursor = this.nextCursor.isEmpty() ? null : this.nextCursor;
         this.refreshSnapshot();
      }
   }

   public void select(JsonObject friend) {
      if (!this.busy) {
         this.selected = text(friend, "id");
         this.moreMessages = false;
         this.peerName = name(friend.getAsJsonObject("user"));
         this.retryId = null;
         this.retryText = null;
         this.messages.clear();
         this.deltaCursor = null;
         this.through = null;
         this.readThrough = null;
         this.refresh();
      }
   }

   public void back() {
      if (!this.busy) {
         this.selected = null;
         this.deltaCursor = null;
         this.messages.clear();
         this.results.clear();
         this.retryId = null;
         this.retryText = null;
         this.through = null;
         this.readThrough = null;
         this.refresh();
      }
   }

   public void search(String query) {
      if (query.trim().length() >= 3 && query.trim().length() <= 254) {
         this.request(operation("search", "query", query.trim()), (response) -> this.replace(this.results, response.getAsJsonArray("users")));
      }
   }

   public void invite(JsonObject user) {
      this.request(operation("invite", "recipientId", text(user, "id")), (response) -> {
         this.results.clear();
         this.dirty = true;
      });
   }

   public void respond(JsonObject friend, String action) {
      this.request(operation("respond", "friendshipId", text(friend, "id"), "action", action), (response) -> this.dirty = true);
   }

   public void send(String value) {
      String text = trimMessage(value);
      if (!this.closed && !this.sessionExpired && this.selected != null && validMessage(text)) {
         if (this.busy) {
            if (!"send".equals(this.busyOperation)) {
               this.queuedSend = text;
               this.queuedFriendship = this.selected;
            }

         } else {
            if (!text.equals(this.retryText)) {
               this.retryId = UUID.randomUUID().toString();
               this.retryText = text;
            }

            this.request(operation("send", "friendshipId", this.selected, "clientId", this.retryId, "text", text), (response) -> {
               this.sentText = text;
               this.retryId = null;
               this.retryText = null;
               JsonObject message = response.has("id") ? response : response.getAsJsonObject("message");
               if (message != null) {
                  boolean exists = false;

                  for(JsonObject existing : this.messages) {
                     if (text(existing, "id").equals(text(message, "id"))) {
                        exists = true;
                        break;
                     }
                  }

                  if (!exists) {
                     this.messages.add(message);
                  }

                  this.sortMessages();
               }

               this.dirty = true;
               this.status = "Message sent";
            });
         }
      }
   }

   public void read() {
      if (this.selected != null && this.through != null && !this.through.equals(this.readThrough) && !this.busy) {
         String position = this.through;
         this.request(operation("read", "friendshipId", this.selected, "through", position), (response) -> this.readThrough = position);
      }
   }

   private void sortMessages() {
      this.messages.sort((a, b) -> (new BigInteger(text(a, "id"))).compareTo(new BigInteger(text(b, "id"))));
   }

   public void older() {
      if (this.selected != null && !this.messages.isEmpty() && this.older) {
         this.request(operation("messages", "friendshipId", this.selected, "before", text((JsonObject)this.messages.get(0), "id")), (response) -> {
            List<JsonObject> previous = new ArrayList(this.messages);
            this.replace(this.messages, response.getAsJsonArray("items"));

            for(JsonObject message : previous) {
               boolean exists = false;

               for(JsonObject existing : this.messages) {
                  if (text(existing, "id").equals(text(message, "id"))) {
                     exists = true;
                     break;
                  }
               }

               if (!exists) {
                  this.messages.add(message);
               }
            }

            this.older = response.get("hasMore").getAsBoolean();
            this.sortMessages();
         });
      }
   }

   public void close() {
      this.closed = true;
      ++this.generation;
      this.transport.cancel();
      this.friends.clear();
      this.messages.clear();
      this.results.clear();
      this.selected = null;
      this.deltaCursor = null;
      this.owner = "";
      this.peerName = "";
      this.cursor = null;
      this.nextCursor = "";
      this.through = null;
      this.readThrough = null;
      this.sentText = null;
      this.retryId = null;
      this.retryText = null;
      this.queuedSend = null;
      this.queuedFriendship = null;
      this.unread = 0;
      this.invitations = 0;
      this.peerRead = "0";
   }

   public interface Transport {
      JsonObject request(JsonObject var1) throws Exception;

      default void cancel() {
      }
   }
}
