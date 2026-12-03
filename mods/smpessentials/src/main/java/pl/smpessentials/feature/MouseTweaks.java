package pl.smpessentials.feature;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1713;
import net.minecraft.class_1719;
import net.minecraft.class_1727;
import net.minecraft.class_1734;
import net.minecraft.class_1735;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import net.minecraft.class_437;
import net.minecraft.class_465;
import net.minecraft.class_481;
import net.minecraft.class_5537;
import pl.smpessentials.Compat;
import pl.smpessentials.mixin.AbstractContainerScreenAccessor;
import pl.smpessentials.module.Modules;

public class MouseTweaks {
   public static final int LEFT = 0;
   public static final int RIGHT = 1;
   public static class_437 openScreen;
   public static class_465<?> handler;
   public static class_1735 oldSelectedSlot;
   public static double accumulatedScrollDelta;
   public static boolean canDoLMBDrag;
   public static boolean canDoRMBDrag;
   public static boolean rmbTweakLeftOriginalSlot;

   public static int button(int eventButton) {
      if (eventButton == 0) {
         return 0;
      } else {
         return eventButton == 1 ? 1 : -1;
      }
   }

   public static void updateScreen(class_437 screen) {
      if (screen != openScreen) {
         openScreen = screen;
         handler = null;
         oldSelectedSlot = null;
         accumulatedScrollDelta = (double)0.0F;
         canDoLMBDrag = false;
         canDoRMBDrag = false;
         rmbTweakLeftOriginalSlot = false;
         if (screen instanceof class_465) {
            class_465<?> container = (class_465)screen;
            handler = container;
         }

      }
   }

   public static AbstractContainerScreenAccessor access() {
      return (AbstractContainerScreenAccessor)handler;
   }

   public static boolean enabled() {
      return Modules.MOUSE_TWEAKS.enabled && handler != null && class_310.method_1551().field_1724 != null;
   }

   public static List<class_1735> slots() {
      return handler.method_17577().field_7761;
   }

   public static class_1735 slotUnderMouse(double x, double y) {
      return access().smpe$getHoveredSlot(x, y);
   }

   public static boolean isIgnored(class_1735 slot) {
      return handler instanceof class_481 && slot.field_7871 != class_310.method_1551().field_1724.method_31548();
   }

   public static boolean isCraftingOutput(class_1735 slot) {
      return slot instanceof class_1734 || slot instanceof class_1719 || slot instanceof class_1727;
   }

   public static void clickSlot(class_1735 slot, int button, boolean shift) {
      access().smpe$slotClicked(slot, slot.field_7874, button, shift ? class_1713.field_7794 : class_1713.field_7790);
   }

   public static void disableRMBDraggingFunctionality() {
      access().smpe$setSkipNextRelease(true);
      if (access().smpe$isQuickCrafting() && access().smpe$getQuickCraftingButton() == 1) {
         access().smpe$setQuickCrafting(false);
      }

   }

   public static class_1799 carried() {
      return class_310.method_1551().field_1724.field_7512.method_34255();
   }

   public static boolean areStacksCompatible(class_1799 a, class_1799 b) {
      return a.method_7960() || b.method_7960() || class_1799.method_7984(a, b) && class_1799.method_31577(a, b);
   }

   public static boolean inPlayerInventory(class_1735 slot) {
      return slot.field_7871 == class_310.method_1551().field_1724.method_31548();
   }

   public static boolean onMouseClicked(class_437 screen, double x, double y, int eventButton) {
      updateScreen(screen);
      int button = button(eventButton);
      if (enabled() && button >= 0) {
         oldSelectedSlot = slotUnderMouse(x, y);
         class_1799 stackOnMouse = carried();
         if (button == 0) {
            if (stackOnMouse.method_7960()) {
               canDoLMBDrag = true;
            }
         } else {
            if (stackOnMouse.method_7960() || !Modules.MOUSE_TWEAKS_RMB.value) {
               return false;
            }

            canDoRMBDrag = true;
            rmbTweakLeftOriginalSlot = false;
         }

         return false;
      } else {
         return false;
      }
   }

   public static void rmbTweakMaybeClickSlot(class_1735 slot, class_1799 stackOnMouse) {
      if (slot != null && !stackOnMouse.method_7960() && !isIgnored(slot) && !isCraftingOutput(slot)) {
         if (!(stackOnMouse.method_7909() instanceof class_5537)) {
            class_1799 selectedSlotStack = slot.method_7677();
            if (!areStacksCompatible(selectedSlotStack, stackOnMouse)) {
               return;
            }

            if (selectedSlotStack.method_7947() == slot.method_7676(selectedSlotStack)) {
               return;
            }
         }

         clickSlot(slot, 1, false);
      }
   }

   public static boolean onMouseReleased(class_437 screen, double x, double y, int eventButton) {
      updateScreen(screen);
      int button = button(eventButton);
      if (enabled() && button >= 0) {
         if (button == 0) {
            canDoLMBDrag = false;
         } else {
            canDoRMBDrag = false;
         }

         return false;
      } else {
         return false;
      }
   }

   public static boolean onMouseDrag(class_437 screen, double x, double y, int eventButton) {
      updateScreen(screen);
      int button = button(eventButton);
      if (enabled() && button >= 0) {
         class_1735 selectedSlot = slotUnderMouse(x, y);
         if (selectedSlot == oldSelectedSlot) {
            return false;
         } else {
            class_1799 stackOnMouse = carried();
            if (canDoRMBDrag && button == 1 && !rmbTweakLeftOriginalSlot) {
               rmbTweakLeftOriginalSlot = true;
               disableRMBDraggingFunctionality();
               rmbTweakMaybeClickSlot(oldSelectedSlot, stackOnMouse);
            }

            oldSelectedSlot = selectedSlot;
            if (selectedSlot != null && !isIgnored(selectedSlot)) {
               if (button == 0) {
                  if (!canDoLMBDrag) {
                     return false;
                  }

                  class_1799 selectedSlotStack = selectedSlot.method_7677();
                  if (selectedSlotStack.method_7960()) {
                     return false;
                  }

                  boolean shiftIsDown = Compat.keyDown(340) || Compat.keyDown(344);
                  if (stackOnMouse.method_7960()) {
                     if (!Modules.MOUSE_TWEAKS_LMB_EMPTY.value || !shiftIsDown) {
                        return false;
                     }

                     clickSlot(selectedSlot, 0, true);
                  } else {
                     if (!Modules.MOUSE_TWEAKS_LMB_ITEM.value) {
                        return false;
                     }

                     if (!areStacksCompatible(selectedSlotStack, stackOnMouse)) {
                        return false;
                     }

                     if (shiftIsDown) {
                        clickSlot(selectedSlot, 0, true);
                     } else {
                        if (stackOnMouse.method_7947() + selectedSlotStack.method_7947() > stackOnMouse.method_7914()) {
                           return false;
                        }

                        clickSlot(selectedSlot, 0, false);
                        if (!isCraftingOutput(selectedSlot)) {
                           clickSlot(selectedSlot, 0, false);
                        }
                     }
                  }
               } else {
                  if (!canDoRMBDrag) {
                     return false;
                  }

                  rmbTweakMaybeClickSlot(selectedSlot, stackOnMouse);
               }

               return false;
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   public static boolean onMouseScrolled(class_437 screen, double x, double y, double scrollDelta) {
      updateScreen(screen);
      if (enabled() && Modules.MOUSE_TWEAKS_WHEEL.value) {
         class_1735 selectedSlot = slotUnderMouse(x, y);
         if (selectedSlot != null && !isIgnored(selectedSlot)) {
            class_1799 selectedSlotStack = selectedSlot.method_7677();
            double scaledDelta = Modules.MOUSE_TWEAKS_SCALING.index == 0 ? scrollDelta : Math.signum(scrollDelta);
            if (accumulatedScrollDelta != (double)0.0F && Math.signum(scaledDelta) != Math.signum(accumulatedScrollDelta)) {
               accumulatedScrollDelta = (double)0.0F;
            }

            accumulatedScrollDelta += scaledDelta;
            int delta = (int)accumulatedScrollDelta;
            accumulatedScrollDelta -= (double)delta;
            if (delta == 0) {
               return true;
            } else {
               List<class_1735> slots = slots();
               int numItemsToMove = Math.abs(delta);
               boolean pushItems = delta < 0;
               int direction = Modules.MOUSE_TWEAKS_WHEEL_DIRECTION.index;
               boolean positionAware = direction == 2 || direction == 3;
               boolean inverted = direction == 1 || direction == 3;
               if (positionAware && otherInventoryIsAbove(selectedSlot, slots)) {
                  pushItems = !pushItems;
               }

               if (inverted) {
                  pushItems = !pushItems;
               }

               if (selectedSlotStack.method_7960()) {
                  return true;
               } else {
                  class_1799 stackOnMouse = carried();
                  if (isCraftingOutput(selectedSlot)) {
                     if (!areStacksCompatible(selectedSlotStack, stackOnMouse)) {
                        return true;
                     } else {
                        if (stackOnMouse.method_7960()) {
                           if (!pushItems) {
                              return true;
                           }

                           while(numItemsToMove-- > 0) {
                              List<class_1735> targetSlots = findPushSlots(slots, selectedSlot, selectedSlotStack.method_7947(), true);
                              if (targetSlots == null) {
                                 break;
                              }

                              clickSlot(selectedSlot, 0, false);

                              for(int i = 0; i < targetSlots.size(); ++i) {
                                 class_1735 slot = (class_1735)targetSlots.get(i);
                                 if (i == targetSlots.size() - 1) {
                                    clickSlot(slot, 0, false);
                                 } else {
                                    int clickTimes = slot.method_7676(slot.method_7677()) - slot.method_7677().method_7947();

                                    while(clickTimes-- > 0) {
                                       clickSlot(slot, 1, false);
                                    }
                                 }
                              }
                           }
                        } else {
                           while(numItemsToMove-- > 0) {
                              clickSlot(selectedSlot, 0, false);
                           }
                        }

                        return true;
                     }
                  } else if (!stackOnMouse.method_7960() && areStacksCompatible(selectedSlotStack, stackOnMouse)) {
                     return true;
                  } else if (pushItems) {
                     if (!stackOnMouse.method_7960() && !selectedSlot.method_7680(stackOnMouse)) {
                        return true;
                     } else {
                        numItemsToMove = Math.min(numItemsToMove, selectedSlotStack.method_7947());
                        List<class_1735> targetSlots = findPushSlots(slots, selectedSlot, numItemsToMove, false);
                        if (targetSlots != null && !targetSlots.isEmpty()) {
                           boolean hadItemOnMouse = !stackOnMouse.method_7960();
                           int pickUpButton = stackOnMouse.method_7960() && selectedSlotStack.method_7947() <= numItemsToMove ? 0 : 1;
                           clickSlot(selectedSlot, pickUpButton, false);
                           class_1799 pickedUpStack = carried();
                           numItemsToMove = Math.min(numItemsToMove, pickedUpStack.method_7947());

                           for(class_1735 slot : targetSlots) {
                              int clickTimes = slot.method_7676(pickedUpStack) - slot.method_7677().method_7947();
                              clickTimes = Math.min(clickTimes, numItemsToMove);
                              numItemsToMove -= clickTimes;

                              while(clickTimes-- > 0) {
                                 clickSlot(slot, 1, false);
                              }
                           }

                           boolean hasLeftoverItems = !carried().method_7960();
                           if (hadItemOnMouse || hasLeftoverItems) {
                              clickSlot(selectedSlot, hadItemOnMouse && hasLeftoverItems ? 1 : 0, false);
                           }

                           return true;
                        } else {
                           return true;
                        }
                     }
                  } else {
                     int maxItemsToMove = selectedSlot.method_7676(selectedSlotStack) - selectedSlotStack.method_7947();
                     numItemsToMove = Math.min(numItemsToMove, maxItemsToMove);

                     while(numItemsToMove > 0) {
                        class_1735 targetSlot = findPullSlot(slots, selectedSlot);
                        if (targetSlot == null) {
                           break;
                        }

                        class_1799 targetSlotStack = targetSlot.method_7677();
                        int numItemsInTargetSlot = targetSlotStack.method_7947();
                        if (isCraftingOutput(targetSlot)) {
                           if (maxItemsToMove < numItemsInTargetSlot) {
                              break;
                           }

                           maxItemsToMove -= numItemsInTargetSlot;
                           numItemsToMove = Math.min(numItemsToMove - 1, maxItemsToMove);
                           if (!stackOnMouse.method_7960() && !selectedSlot.method_7680(stackOnMouse)) {
                              break;
                           }

                           clickSlot(selectedSlot, 0, false);
                           clickSlot(targetSlot, 0, false);
                           clickSlot(selectedSlot, 0, false);
                        } else {
                           boolean hadItemOnMouse = !stackOnMouse.method_7960();
                           if (hadItemOnMouse && !targetSlot.method_7680(stackOnMouse)) {
                              break;
                           }

                           int pickUpButton = stackOnMouse.method_7960() && targetSlotStack.method_7947() == 1 ? 0 : 1;
                           clickSlot(targetSlot, pickUpButton, false);
                           int numPickedUp = carried().method_7947();
                           int numItemsToMoveFromTargetSlot = Math.min(numPickedUp, numItemsToMove);
                           if (numItemsToMoveFromTargetSlot == numPickedUp) {
                              clickSlot(selectedSlot, 0, false);
                           } else {
                              for(int i = 0; i < numItemsToMoveFromTargetSlot; ++i) {
                                 clickSlot(selectedSlot, 1, false);
                              }
                           }

                           maxItemsToMove -= numItemsToMoveFromTargetSlot;
                           numItemsToMove -= numItemsToMoveFromTargetSlot;
                           boolean hasLeftoverItems = !carried().method_7960();
                           if (hadItemOnMouse || hasLeftoverItems) {
                              clickSlot(targetSlot, hadItemOnMouse && hasLeftoverItems ? 1 : 0, false);
                           }
                        }
                     }

                     return true;
                  }
               }
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean otherInventoryIsAbove(class_1735 selectedSlot, List<class_1735> slots) {
      boolean selectedIsInPlayerInventory = inPlayerInventory(selectedSlot);
      int below = 0;
      int above = 0;

      for(class_1735 slot : slots) {
         if (inPlayerInventory(slot) != selectedIsInPlayerInventory) {
            if (slot.field_7872 < selectedSlot.field_7872) {
               ++above;
            } else {
               ++below;
            }
         }
      }

      return above > below;
   }

   public static class_1735 findPullSlot(List<class_1735> slots, class_1735 selectedSlot) {
      boolean firstToLast = Modules.MOUSE_TWEAKS_SEARCH_ORDER.index == 0;
      int start = firstToLast ? 0 : slots.size() - 1;
      int end = firstToLast ? slots.size() : -1;
      int step = firstToLast ? 1 : -1;
      class_1799 selectedSlotStack = selectedSlot.method_7677();
      boolean findInPlayerInventory = !inPlayerInventory(selectedSlot);

      for(int i = start; i != end; i += step) {
         class_1735 slot = (class_1735)slots.get(i);
         if (!isIgnored(slot) && findInPlayerInventory == inPlayerInventory(slot)) {
            class_1799 stack = slot.method_7677();
            if (!stack.method_7960() && areStacksCompatible(selectedSlotStack, stack)) {
               return slot;
            }
         }
      }

      return null;
   }

   public static List<class_1735> findPushSlots(List<class_1735> slots, class_1735 selectedSlot, int itemCount, boolean mustDistributeAll) {
      class_1799 selectedSlotStack = selectedSlot.method_7677();
      boolean findInPlayerInventory = !inPlayerInventory(selectedSlot);
      List<class_1735> result = new ArrayList();
      List<class_1735> goodEmptySlots = new ArrayList();

      for(int i = 0; i != slots.size() && itemCount > 0; ++i) {
         class_1735 slot = (class_1735)slots.get(i);
         if (!isIgnored(slot) && findInPlayerInventory == inPlayerInventory(slot) && !isCraftingOutput(slot)) {
            class_1799 stack = slot.method_7677();
            if (stack.method_7960()) {
               if (slot.method_7680(selectedSlotStack)) {
                  goodEmptySlots.add(slot);
               }
            } else if (areStacksCompatible(selectedSlotStack, stack) && stack.method_7947() < slot.method_7676(stack)) {
               result.add(slot);
               itemCount -= Math.min(itemCount, slot.method_7676(stack) - stack.method_7947());
            }
         }
      }

      for(int i = 0; i != goodEmptySlots.size() && itemCount > 0; ++i) {
         class_1735 slot = (class_1735)goodEmptySlots.get(i);
         result.add(slot);
         itemCount -= Math.min(itemCount, slot.method_7676(selectedSlotStack));
      }

      return mustDistributeAll && itemCount > 0 ? null : result;
   }
}
