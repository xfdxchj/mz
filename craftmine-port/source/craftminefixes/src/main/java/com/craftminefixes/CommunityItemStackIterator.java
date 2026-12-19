package com.craftminefixes;

import java.util.Iterator;
import java.util.NoSuchElementException;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemContainerContents;

/** Iterates nested item stacks in bundles and container items as well as root inventory slots. */
public final class CommunityItemStackIterator implements Iterator<ItemStack> {
    private final Iterator<ItemStack> root;
    private CommunityItemStackIterator nested;

    public CommunityItemStackIterator(Iterator<ItemStack> root) {
        this.root = root;
    }

    @Override
    public boolean hasNext() {
        return (nested != null && nested.hasNext()) || root.hasNext();
    }

    @Override
    public ItemStack next() {
        if (nested != null && nested.hasNext()) {
            return nested.next();
        }
        if (!root.hasNext()) {
            throw new NoSuchElementException("No more item stacks");
        }
        ItemStack stack = root.next();
        Iterator<ItemStack> children = childrenOf(stack);
        if (children != null && children.hasNext()) {
            nested = new CommunityItemStackIterator(children);
            return nested.next();
        }
        nested = null;
        return stack;
    }

    private static Iterator<ItemStack> childrenOf(ItemStack stack) {
        BundleContents bundle = stack.get(DataComponents.BUNDLE_CONTENTS);
        if (bundle != null) return bundle.items().iterator();
        ItemContainerContents container = stack.get(DataComponents.CONTAINER);
        if (container != null) return container.stream().iterator();
        return null;
    }
}
