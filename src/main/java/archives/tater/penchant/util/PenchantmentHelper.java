package archives.tater.penchant.util;

import archives.tater.penchant.PenchantmentDefinition;
import archives.tater.penchant.api.CanEnchantCallback;
import archives.tater.penchant.api.EnchantmentCompatibleCallback;
import archives.tater.penchant.mixin.EnchantmentHelperAccessor;
import archives.tater.penchant.registry.PenchantFlag;
import archives.tater.penchant.registry.PenchantItemTags;

import net.fabricmc.fabric.api.item.v1.EnchantingContext;
import net.fabricmc.loader.api.FabricLoader;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.ChiseledBookShelfBlock;
import net.minecraft.world.level.block.EnchantingTableBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

import static java.lang.Math.abs;

public class PenchantmentHelper {
    public static final boolean ITEM_DESCRIPTIONS_INSTALLED = FabricLoader.getInstance().isModLoaded("item_descriptions");

    private PenchantmentHelper() {}

    public static List<BlockPos> LENIENT_BOOKSHELF_OFFSETS = BlockPos.betweenClosedStream(-3, -2, -3, 3, 2, 3)
            .filter(blockPos -> abs(blockPos.getX()) >= 2 || abs(blockPos.getZ()) >= 2 || blockPos.getY() >= 2 || blockPos.getY() <= -1)
            .map(BlockPos::immutable)
            .toList();

    public static ScopedValue<@Nullable Unit> NO_LEVEL_NAME_CONTEXT = ScopedValue.newInstance();

    public static Component getName(Holder<Enchantment> enchantment) {
        return ScopedValue.where(NO_LEVEL_NAME_CONTEXT, Unit.INSTANCE).call(() ->
                Enchantment.getFullname(enchantment, 1)
        );
    }

    public static int getProgressCostFactor(Holder<Enchantment> enchantment, int targetLevel) {
        return PenchantmentDefinition.getDefinition(enchantment).getProgressCostFactor(targetLevel);
    }

    public static int getBookRequirement(Holder<Enchantment> enchantment) {
        return PenchantmentDefinition.getDefinition(enchantment).bookRequirement();
    }

    public static int getXpLevelCost(Holder<Enchantment> enchantment) {
        return PenchantmentDefinition.getDefinition(enchantment).experienceCost();
    }

    public static DataComponentType<ItemEnchantments> getComponentType(ItemStack stack) {
        return EnchantmentHelperAccessor.callGetComponentType(stack);
    }

    public static boolean isEnchantmentContainer(ItemStack stack) {
        return stack.is(PenchantItemTags.ENCHANTMENT_CONTAINERS) || getComponentType(stack) == DataComponents.STORED_ENCHANTMENTS;
    }

    public static boolean canEnchantItem(ItemStack stack, Holder<Enchantment> enchantment) {
        return CanEnchantCallback.ITEM.invoker().canEnchant(stack, enchantment).orElseGet(() ->
                isEnchantmentContainer(stack) || stack.getItem().getDefaultInstance().canBeEnchantedWith(enchantment, EnchantingContext.ACCEPTABLE)
        );
    }

    public static ItemEnchantments getEnchantments(ItemStack stack) {
        return EnchantmentHelper.getEnchantmentsForCrafting(stack);
    }

    public static boolean hasEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return getEnchantments(stack).keySet().contains(enchantment);
    }

    public static boolean canEnchant(ItemStack stack, Holder<Enchantment> enchantment) {
        return !hasEnchantment(stack, enchantment) && CanEnchantCallback.STACK.invoker().canEnchant(stack, enchantment).orElseGet(() ->
                canEnchantItem(stack, enchantment) && (isEnchantmentContainer(stack) || stack.canBeEnchantedWith(enchantment, EnchantingContext.ACCEPTABLE)) && EnchantmentHelper.isEnchantmentCompatible(getEnchantments(stack).keySet(), enchantment)
        );
    }

    public static boolean areCompatible(Holder<Enchantment> enchantment, Holder<Enchantment> existing, ItemStack stack, HolderLookup.Provider registries) {
        if (enchantment.equals(existing)) return true;

        return EnchantmentCompatibleCallback.EVENT.invoker().areCompatible(enchantment, existing, stack, registries).orElseGet(() ->
                Enchantment.areCompatible(enchantment, existing)
        );
    }

    public static ItemStack fixBookType(ItemStack stack) {
        if (getEnchantments(stack).isEmpty()) {
            if (stack.is(Items.ENCHANTED_BOOK))
                return stack.transmuteCopy(Items.BOOK);
        } else {
            if (stack.is(Items.BOOK))
                return stack.transmuteCopy(Items.ENCHANTED_BOOK);
        }
        return stack;
    }

    public static ItemStack updateEnchantments(ItemStack stack, Consumer<ItemEnchantments.Mutable> updater) {
        // not using EnchantmentHelper.updateEnchantments because it doesn't allow enchanting normal books
        var type = isEnchantmentContainer(stack) ? DataComponents.STORED_ENCHANTMENTS : getComponentType(stack);
        var enchantments = stack.getOrDefault(type, ItemEnchantments.EMPTY);
        var mutable = new ItemEnchantments.Mutable(enchantments);
        updater.accept(mutable);
        var newEnchantments = mutable.toImmutable();
        stack.set(type, newEnchantments);

        return fixBookType(stack);
    }

    public static ItemStack enchant(ItemStack stack, Holder<Enchantment> enchantment) {
        var effectiveStack = stack.is(Items.BOOK) ? stack.transmuteCopy(Items.ENCHANTED_BOOK) : stack;
        effectiveStack.enchant(enchantment, 1);
        return fixBookType(effectiveStack);
    }

    public static List<BlockPos> getBookshelfOffsets(List<BlockPos> original) {
        return PenchantFlag.LENIENT_BOOKSHELF_PLACEMENT.isEnabled() ? LENIENT_BOOKSHELF_OFFSETS : original;
    }

    public static List<BlockPos> getBookshelfOffsets() {
        return getBookshelfOffsets(EnchantingTableBlock.BOOKSHELF_OFFSETS);
    }

    public static float getBookCount(BlockGetter level, BlockPos pos) {
        var state = level.getBlockState(pos);
        if (state.hasProperty(BlockStateProperties.CHISELED_BOOKSHELF_SLOT_0_OCCUPIED))
            return (int) ChiseledBookShelfBlock.SLOT_OCCUPIED_PROPERTIES.stream().filter(state::getValue).count();
        if (state.hasProperty(LecternBlock.HAS_BOOK))
            return state.getValue(LecternBlock.HAS_BOOK) ? 4 : 3;
        return 3;
    }
}
