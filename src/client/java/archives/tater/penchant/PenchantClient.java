package archives.tater.penchant;

import archives.tater.penchant.client.FontUtils;
import archives.tater.penchant.client.KeyMappingExt;
import archives.tater.penchant.client.PenchantClientConfig;
import archives.tater.penchant.client.gui.screen.PenchantmentScreen;
import archives.tater.penchant.component.EnchantmentProgress;
import archives.tater.penchant.network.EnchantmentLevelUpPayload;
import archives.tater.penchant.registry.PenchantComponents;
import archives.tater.penchant.registry.PenchantItemTags;
import archives.tater.penchant.registry.PenchantMenus;
import archives.tater.penchant.util.ScopedValue;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientWorldEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Type;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentHolder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.LinkedList;
import java.util.List;

import static archives.tater.penchant.util.PenchantUtil.containsIgnoreStyle;
import static java.util.Objects.requireNonNull;
import static net.minecraft.util.Util.makeDescriptionId;


public class PenchantClient implements ClientModInitializer {
    private static KeyMappingExt keybind(Identifier id, int key, String category) {
        return (KeyMappingExt) KeyBindingHelper.registerKeyBinding(new KeyMappingExt(makeDescriptionId("key", id), Type.KEYSYM, key, category));
    }

    private static final String PENCHANT_CATEGORY = makeDescriptionId("key.category", Penchant.id(Penchant.MOD_ID));
    public static final KeyMappingExt SHOW_PROGRESS_KEYBIND = keybind(
            Penchant.id("show_progress"),
            InputConstants.KEY_LCONTROL,
            PENCHANT_CATEGORY
    );

    public static final PenchantClientConfig CONFIG = PenchantClientConfig.createToml(
            FabricLoader.getInstance().getConfigDir(),
            Penchant.MOD_ID,
            "client"
    );

    public static final ScopedValue<ItemStack> TOOLTIP_ITEM = ScopedValue.newInstance();

    public static final Identifier TOOLTIP_EVENT_PHASE = Penchant.id("enchantment_tooltip_modifications");

    private static final List<EnchantmentLevelUpPayload> recentLevelups = new LinkedList<>();
    private static int recentLevelupsTimeout = 0;

    private static final int LEVELUP_TIMEOUT = 60;

    public static boolean shouldShowProgress() {
        return CONFIG.alwaysShowTooltipProgress || SHOW_PROGRESS_KEYBIND.isDownAnywhere();
    }

    public static boolean shouldShowKeyHint() {
        return !shouldShowProgress() && CONFIG.showTooltipKeyHint;
    }

    public static int getBarWidth() {
        return CONFIG.barWidth;
    }

    public static Component getProgressKeyHint() {
        return Component.translatable("penchant.tooltip.progress.key", Component.keybind(SHOW_PROGRESS_KEYBIND.getName()))
                .withStyle(ChatFormatting.DARK_GRAY);
    }

    public static Component getProgressTooltip(EnchantmentProgress progress, Holder<Enchantment> enchantment, int level, DataComponentHolder components) {
        if (level >= enchantment.value().getMaxLevel())
            return Component.literal("   ")
                    .append(FontUtils.getBar(getBarWidth(), getBarWidth()))
                    .append(" ")
                    .append(Component.translatable("penchant.tooltip.progress.max"))
                    .withStyle(ChatFormatting.LIGHT_PURPLE);

        var maxProgress = EnchantmentProgress.getMaxProgress(enchantment, level, components);

        return Component.literal("   ")
                .append(FontUtils.getBar(getBarWidth(), getBarWidth() * progress.getProgress(enchantment) / maxProgress))
                .append(" ")
                .append(Component.translatable("penchant.tooltip.progress",
                        Component.literal(Integer.toString(progress.getProgress(enchantment))).withStyle(ChatFormatting.LIGHT_PURPLE),
                        maxProgress
                ).withStyle(ChatFormatting.DARK_GRAY))
                ;
    }

    private static Component getNotificationName(ItemStack stack) {
        var name = Component.empty().append(stack.getHoverName());
        if (stack.has(DataComponents.CUSTOM_NAME)) name.withStyle(ChatFormatting.ITALIC);
        if (stack.getRarity() != Rarity.RARE) name.withStyle(stack.getRarity().color());
        return name;
    }

    @Override
	public void onInitializeClient() {
		// This entrypoint is suitable for setting up client-specific logic, such as rendering.
        MenuScreens.register(PenchantMenus.PENCHANTMENT_MENU, PenchantmentScreen::new);

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            PenchantmentDefinition.buildCache(requireNonNull(client.level).registryAccess());
        });

        ClientPlayNetworking.registerGlobalReceiver(EnchantmentLevelUpPayload.TYPE, (payload, context) -> {
            if (!CONFIG.showLevelUpNotification) return;
            recentLevelups.add(payload);
            recentLevelupsTimeout = LEVELUP_TIMEOUT;
            context.player().displayClientMessage(ComponentUtils.formatList(recentLevelups, Component.literal(", "), payload1 -> Component.translatable(
                    "penchant.level_up",
                    payload1.enchantment().value().description().copy().withStyle(ChatFormatting.LIGHT_PURPLE),
                    Component.translatable("enchantment.level." + payload1.level()),
                    getNotificationName(payload1.stack())
            )), true);
        });

        ClientTickEvents.END_CLIENT_TICK.register(minecraft -> {
            if (recentLevelupsTimeout > 0)
                if (--recentLevelupsTimeout <= 0)
                    recentLevelups.clear();
        });

        ClientWorldEvents.AFTER_CLIENT_WORLD_CHANGE.register((minecraft, level) -> {
            recentLevelups.clear();
            recentLevelupsTimeout = 0;
        });

        ItemTooltipCallback.EVENT.addPhaseOrdering(Identifier.fromNamespaceAndPath("enchiridion", "enchantment_tooltip_modifications"), TOOLTIP_EVENT_PHASE);
        ItemTooltipCallback.EVENT.register(TOOLTIP_EVENT_PHASE, (stack, tooltipContext, tooltipFlag, lines) -> {
            if (stack.has(DataComponents.STORED_ENCHANTMENTS) || stack.is(PenchantItemTags.MAX_LEVEL_ENCHANTMENTS) || !shouldShowProgress() && !tooltipFlag.shouldDisplayAllInformation()) return;

            var enchantments = stack.getEnchantments();
            if (enchantments.isEmpty()) return;
            var progress = stack.getOrDefault(PenchantComponents.ENCHANTMENT_PROGRESS, EnchantmentProgress.EMPTY);

            for (var iter = lines.listIterator(); iter.hasNext();) {
                var line = iter.next();

                for (var entry : enchantments.entrySet()) {
                    var enchantment = entry.getKey();
                    if (!EnchantmentProgress.shouldShowTooltip(enchantment)) continue;
                    if (!containsIgnoreStyle(line, enchantment.value().description())) continue;
                    iter.add(getProgressTooltip(progress, enchantment, entry.getIntValue(), stack));
                    break;
                }
            }
        });
	}
}
