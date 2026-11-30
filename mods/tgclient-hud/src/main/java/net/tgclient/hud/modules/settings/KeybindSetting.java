package net.tgclient.hud.modules.settings;

public class KeybindSetting extends Setting<Integer> {
   public KeybindSetting(String name, String description, int defaultKey) {
      super(name, description, defaultKey);
   }

   public int getKey() {
      return (Integer)this.getValue();
   }

   public void setKey(int key) {
      this.setValue(key);
   }
}
