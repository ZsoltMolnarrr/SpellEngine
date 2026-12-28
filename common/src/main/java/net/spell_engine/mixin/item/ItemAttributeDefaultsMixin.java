package net.spell_engine.mixin.item;

import com.google.common.collect.ImmutableMultimap;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.item.Item;
import net.spell_engine.utils.AttributeModifierUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/// Serves the per-item attribute modifier defaults registered through `AttributeModifierUtil.setItemModifiers`
/// (the 1.20.1 stand-in for `Item.Settings#attributeModifiers`) as the item's own base modifiers.
/// The vanilla classes that override this method are covered by {@link EquipmentAttributeDefaultsMixin}.
///
/// Only the vanilla base value is substituted, never the return value and never the `ItemStack` level result:
/// those also carry what other mods add (mixins, Forge's `ItemAttributeModifierEvent`, Fabric's
/// `ModifyItemAttributeModifiersCallback`), which has to be kept. Stacks with their own `AttributeModifiers` NBT
/// never reach this method.
@Mixin(Item.class)
public abstract class ItemAttributeDefaultsMixin {
    @ModifyExpressionValue(
            method = "getAttributeModifiers(Lnet/minecraft/entity/EquipmentSlot;)Lcom/google/common/collect/Multimap;",
            at = @At(value = "INVOKE", target = "Lcom/google/common/collect/ImmutableMultimap;of()Lcom/google/common/collect/ImmutableMultimap;", remap = false))
    private ImmutableMultimap<EntityAttribute, EntityAttributeModifier> spellEngine_attributeDefaults(
            ImmutableMultimap<EntityAttribute, EntityAttributeModifier> original, EquipmentSlot slot) {
        var defaults = AttributeModifierUtil.itemModifiers((Item) (Object) this);
        return defaults != null ? ImmutableMultimap.copyOf(defaults.forSlot(slot)) : original;
    }
}
