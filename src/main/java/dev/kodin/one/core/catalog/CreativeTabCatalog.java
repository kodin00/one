package dev.kodin.one.core.catalog;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Module-facing catalog for the shared One creative inventory tab.
 */
public final class CreativeTabCatalog {
	private final List<Supplier<? extends ItemLike>> entries = new ArrayList<>();
	private Supplier<? extends ItemLike> icon = () -> Items.NETHER_STAR;
	private boolean frozen;

	public synchronized CreativeTabCatalog add(Supplier<? extends ItemLike> entry) {
		requireOpen();
		entries.add(Objects.requireNonNull(entry, "entry"));
		return this;
	}

	@SafeVarargs
	public final synchronized CreativeTabCatalog addAll(Supplier<? extends ItemLike>... newEntries) {
		for (Supplier<? extends ItemLike> entry : newEntries) {
			add(entry);
		}
		return this;
	}

	public synchronized CreativeTabCatalog icon(Supplier<? extends ItemLike> icon) {
		requireOpen();
		this.icon = Objects.requireNonNull(icon, "icon");
		return this;
	}

	synchronized void freeze() {
		frozen = true;
	}

	synchronized ItemStack createIcon() {
		Item item = requireItem(icon, "creative tab icon");
		return new ItemStack(item);
	}

	synchronized List<ItemStack> createEntries() {
		List<ItemStack> stacks = new ArrayList<>(entries.size());

		for (Supplier<? extends ItemLike> entry : entries) {
			Item item = requireItem(entry, "creative tab entry");

			if (item != Items.AIR && stacks.stream().noneMatch(stack -> stack.is(item))) {
				stacks.add(new ItemStack(item));
			}
		}

		return List.copyOf(stacks);
	}

	private static Item requireItem(Supplier<? extends ItemLike> supplier, String role) {
		ItemLike value = Objects.requireNonNull(supplier.get(), role + " supplier returned null");
		return Objects.requireNonNull(value.asItem(), role + " does not expose an item");
	}

	private void requireOpen() {
		if (frozen) {
			throw new IllegalStateException("The creative tab catalog is already frozen");
		}
	}
}
