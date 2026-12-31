package com.tsuo1951.everythingisfast.mixin;

import net.minecraftforge.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

public final class EifMixinPlugin implements IMixinConfigPlugin {
    @Override
    public boolean shouldApplyMixin(String target, String mixin) {
        if (!mixin.startsWith("com.tsuo1951.everythingisfast.mixin.mods.embeddium.batch.")) {
            return true;
        }

        LoadingModList mods = LoadingModList.get();
        if (mods == null || mods.getModFileById("oculus") != null
                || Boolean.getBoolean("everythingisfast.disableDrawBatchCache")) {
            return false;
        }

        // Only target the inspected Forge layout and its specific mesh invalidation hooks.
        return mods.getMods().stream().anyMatch(mod -> mod.getModId().equals("embeddium")
                && mod.getVersion().toString().matches("0\\.3\\.31(?:\\+mc1\\.20\\.1)?"));
    }

    @Override public void onLoad(String mixinPackage) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
    @Override public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
}
