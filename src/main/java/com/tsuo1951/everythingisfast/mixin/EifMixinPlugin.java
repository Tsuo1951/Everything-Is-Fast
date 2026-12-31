package com.tsuo1951.everythingisfast.mixin;

import net.minecraftforge.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

public final class EifMixinPlugin implements IMixinConfigPlugin {
    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (mixinClassName.startsWith("com.tsuo1951.everythingisfast.mixin.mods.embeddium.")) {
            LoadingModList mods = LoadingModList.get();
            return mods != null && mods.getModFileById("embeddium") != null;
        }
        if (!mixinClassName.startsWith("com.tsuo1951.everythingisfast.mixin.minecraft.model.")) {
            return true;
        }

        // These renderers already manage pose reuse at the same ModelPart call sites.
        LoadingModList mods = LoadingModList.get();
        return mods != null && mods.getModFileById("embeddium") == null
                && mods.getModFileById("rubidium") == null;
    }

    @Override public void onLoad(String mixinPackage) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
    @Override public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
}
