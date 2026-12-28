package ru.drinkcraft;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.*;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Server-owned item inventory. Opening stack is locked for the whole session. */
public final class BackpackMenu extends Menus.Base {
    final int size,rows,locked,playerY;
    final int hotbar;
    private final ItemStack backing;
    private final InventoryBasic bag;
    private boolean loading=true;
    public BackpackMenu(EntityPlayer p,World w,int hotbar,int size){
        super(p,w,BlockPos.ORIGIN,9,0);this.hotbar=hotbar;this.size=size;rows=size/9;playerY=47+rows*18;locked=GearRules.lockedSlot(size,hotbar);backing=p.inventory.getStackInSlot(hotbar);
        bag=new InventoryBasic("Backpack",false,size){
            @Override public void markDirty(){super.markDirty();if(!loading&&!world.isRemote)save();}
        };
        if(!w.isRemote){NonNullList<ItemStack> items=BackpackItem.contents(backing,size);for(int i=0;i<size;i++)bag.setInventorySlotContents(i,items.get(i));}
        for(int i=0;i<size;i++)addSlotToContainer(new Slot(bag,i,12+(i%9)*18,29+(i/9)*18){
            @Override public boolean isItemValid(ItemStack s){return BackpackItem.allowed(s);}
        });
        for(int i=0;i<27;i++)addSlotToContainer(new Slot(p.inventory,9+i,12+i%9*18,playerY+i/9*18));
        for(int i=0;i<9;i++){
            int index=i;
            addSlotToContainer(new Slot(p.inventory,i,12+i*18,playerY+58){
                @Override public boolean canTakeStack(EntityPlayer player){return index!=BackpackMenu.this.hotbar;}
                @Override public boolean isItemValid(ItemStack s){return index!=BackpackMenu.this.hotbar&&super.isItemValid(s);}
            });
        }
        loading=false;
    }
    private boolean validBacking(){ItemStack s=player.inventory.getStackInSlot(hotbar);return s.getItem() instanceof BackpackItem&&((BackpackItem)s.getItem()).size==size&&(world.isRemote||s==backing);}
    @Override public boolean canInteractWith(EntityPlayer p){return p==player&&p.isEntityAlive()&&p.world==world&&validBacking();}
    private void save(){
        if(loading||world.isRemote||!validBacking())return;
        NonNullList<ItemStack> items=NonNullList.withSize(size,ItemStack.EMPTY);
        for(int i=0;i<size;i++)items.set(i,bag.getStackInSlot(i));
        NBTTagCompound n=backing.hasTagCompound()?backing.getTagCompound():new NBTTagCompound();
        n.setTag("BackpackItems",ItemStackHelper.saveAllItems(new NBTTagCompound(),items));
        backing.setTagCompound(n);player.inventory.markDirty();
    }
    @Override public boolean canMergeSlot(ItemStack s,Slot slot){return slot.slotNumber!=locked&&super.canMergeSlot(s,slot);}
    @Override public boolean canDragIntoSlot(Slot slot){return slot.slotNumber!=locked&&super.canDragIntoSlot(slot);}
    @Override public ItemStack slotClick(int slot,int drag,ClickType type,EntityPlayer p){
        if(!canInteractWith(p)||!GearRules.canClick(size,hotbar,slot,type==ClickType.SWAP,drag))return ItemStack.EMPTY;
        ItemStack result=super.slotClick(slot,drag,type,p);if(!world.isRemote)save();return result;
    }
    @Override public ItemStack transferStackInSlot(EntityPlayer p,int index){
        if(!canInteractWith(p)||index<0||index>=inventorySlots.size()||index==locked)return ItemStack.EMPTY;
        Slot slot=inventorySlots.get(index);if(!slot.getHasStack()||!slot.canTakeStack(p))return ItemStack.EMPTY;
        ItemStack s=slot.getStack(),copy=s.copy();
        if(index<size){if(!mergeItemStack(s,size,inventorySlots.size(),true))return ItemStack.EMPTY;}
        else{if(!BackpackItem.allowed(s)||!mergeItemStack(s,0,size,false))return ItemStack.EMPTY;}
        if(s.isEmpty())slot.putStack(ItemStack.EMPTY);else slot.onSlotChanged();
        if(s.getCount()==copy.getCount())return ItemStack.EMPTY;slot.onTake(p,s);if(!world.isRemote)save();return copy;
    }
    @Override public void onContainerClosed(EntityPlayer p){if(!world.isRemote)save();super.onContainerClosed(p);}
}
