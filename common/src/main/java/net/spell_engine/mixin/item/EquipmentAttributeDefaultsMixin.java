package net.spell_engine.mixin.item;

import com.google.common.collect.Multimap;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.MiningToolItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.TridentItem;
import net.spell_engine.utils.AttributeModifierUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/// {@link ItemAttributeDefaultsMixin} for the vanilla classes that override `Item#getAttributeModifiers` (all of them).
/// Each returns its own `attributeModifiers` field in its own slot, and calls `super` for the others. Only the field
/// read is substituted: the `super` result already has the defaults, and possibly additions of other mods.
/// Every target class matches exactly one of the injection points.
@Mixin({SwordItem.class, MiningToolItem.class, ArmorItem.class, TridentItem.class})
public abstract class EquipmentAttributeDefaultsMixin {
    @ModifyExpressionValue(
            method = "getAttributeModifiers(Lnet/minecraft/entity/EquipmentSlot;)Lcom/google/common/collect/Multimap;",
            at = {
                    @At(value = "FIELD", target = "Lnet/minecraft/item/SwordItem;attributeModifiers:Lcom/google/common/collect/Multimap;"),
                    @At(value = "FIELD", target = "Lnet/minecraft/item/MiningToolItem;attributeModifiers:Lcom/google/common/collect/Multimap;"),
                    @At(value = "FIELD", target = "Lnet/minecraft/item/ArmorItem;attributeModifiers:Lcom/google/common/collect/Multimap;"),
                    @At(value = "FIELD", target = "Lnet/minecraft/item/TridentItem;attributeModifiers:Lcom/google/common/collect/Multimap;")
            })
    private Multimap<EntityAttribute, EntityAttributeModifier> spellEngine_attributeDefaults(
            Multimap<EntityAttribute, EntityAttributeModifier> original, EquipmentSlot slot) {
        var defaults = AttributeModifierUtil.itemModifiers((Item) (Object) this);
        return defaults != null ? defaults.forSlot(slot) : original;
    }
}
