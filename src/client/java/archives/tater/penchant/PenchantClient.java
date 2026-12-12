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

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLevelEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingContext;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.item.v1.ItemComponentTooltipProviderRegistry;
import net.fabricmc.loader.api.FabricLoader;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Type;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.Holder;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.TextColor;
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
    private static KeyMappingExt keybind(Identifier id, int key, KeyMapping.Category category, KeyMappingContext context) {
        return (KeyMappingExt) KeyMappingHelper.registerKeyMapping(new KeyMappingExt(makeDescriptionId("key", id), Type.KEYBOARD, key, category), context);
    }

    private static final KeyMapping.Category PENCHANT_CATEGORY = KeyMapping.Category.register(Penchant.id(Penchant.MOD_ID));
    public static final KeyMappingExt SHOW_PROGRESS_KEYBIND = keybind(
            Penchant.id("show_progress"),
            InputConstants.KEY_LCONTROL,
            PENCHANT_CATEGORY,
            KeyMappingContext.IN_SCREEN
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
                .withColor(TextColor.DARK_GRAY);
    }

    public static Component getProgressTooltip(EnchantmentProgress progress, Holder<Enchantment> enchantment, int level, DataComponentGetter components) {
        if (level >= enchantment.value().getMaxLevel())
            return Component.literal("   ")
                    .append(FontUtils.getBar(getBarWidth(), getBarWidth()))
                    .append(" ")
                    .append(Component.translatable("penchant.tooltip.progress.max"))
                    .withColor(TextColor.LIGHT_PURPLE);

        var maxProgress = EnchantmentProgress.getMaxProgress(enchantment, level, components);

        return Component.literal("   ")
                .append(FontUtils.getBar(getBarWidth(), getBarWidth() * progress.getProgress(enchantment) / maxProgress))
                .append(" ")
                .append(Component.translatable("penchant.tooltip.progress",
                        Component.literal(Integer.toString(progress.getProgress(enchantment))).withColor(TextColor.LIGHT_PURPLE),
                        maxProgress
                ).withColor(TextColor.DARK_GRAY))
                ;
    }

    private static Component getNotificationName(ItemStack stack) {
        if (stack.getRarity() != Rarity.RARE) return stack.getStyledHoverName();
        var customName = stack.getCustomName();
        return customName != null ? customName.copy().withStyle(ChatFormatting.ITALIC) : stack.getItemName();
    }

    @Override
	public void onInitializeClient() {
		// This entrypoint is suitable for setting up client-specific logic, such as rendering.
        MenuScreens.register((WritableRegistry<MenuScreens.ScreenConstructor<?,?>>) BuiltInClientRegistries.MENU_SCREEN, PenchantMenus.PENCHANTMENT_MENU, PenchantmentScreen::new);

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            PenchantmentDefinition.buildCache(requireNonNull(client.level).registryAccess());
        });

        ClientPlayNetworking.registerGlobalReceiver(EnchantmentLevelUpPayload.TYPE, (payload, context) -> {
            if (!CONFIG.showLevelUpNotification) return;
            recentLevelups.add(payload);
            recentLevelupsTimeout = LEVELUP_TIMEOUT;
            context.player().sendOverlayMessage(ComponentUtils.formatList(recentLevelups, Component.literal(", "), payload1 -> Component.translatable(
                    "penchant.level_up",
                    payload1.enchantment().value().description().copy().withColor(TextColor.LIGHT_PURPLE),
                    Component.translatable("enchantment.level." + payload1.level()),
                    getNotificationName(payload1.stack())
            )));
        });

        ClientTickEvents.END_CLIENT_TICK.register(_ -> {
            if (recentLevelupsTimeout > 0)
                if (--recentLevelupsTimeout <= 0)
                    recentLevelups.clear();
        });

        ClientLevelEvents.AFTER_CLIENT_LEVEL_CHANGE.register((_, _) -> {
            recentLevelups.clear();
            recentLevelupsTimeout = 0;
        });

        ItemComponentTooltipProviderRegistry.addBefore(DataComponents.STORED_ENCHANTMENTS, PenchantComponents.RANDOM_ENCHANTMENT);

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
