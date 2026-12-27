/*
 * Ported from E33Chat Animated Image Fix (commit 4a4d17c):
 * https://github.com/GLDYM/E33ChatAnimatedFix
 * MIT License, Copyright (c) Polaris_Light.
 */
package org.kots.kotsmixins.mixins.mod.e33chat;

import com.niuqu.chatbubble.image.AnimatedImageLoader;
import me.fallenbreath.conditionalmixin.api.annotation.Condition;
import me.fallenbreath.conditionalmixin.api.annotation.Restriction;
import org.kots.kotsmixins.config.ConfigManager;
import org.kots.kotsmixins.reference.ModReference;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Restriction(require = @Condition(value = ModReference.E33CHAT))
@Mixin(value = AnimatedImageLoader.class, remap = false)
public abstract class AnimatedImageLoaderMixin {
    @Inject(method = "looksAnimated", at = @At("HEAD"), cancellable = true, remap = false)
    private static void kotsmixins$recognizeSignedImage(String url, String nameHint, CallbackInfoReturnable<Boolean> cir) {
        if (!ConfigManager.getClient().e33ChatAnimatedFix)
            return;

        if (hasAnimationHint(url) || hasAnimationHint(nameHint))
            cir.setReturnValue(true);
    }

    private static boolean hasAnimationHint(String value) {
        if (value == null || value.isBlank()) {
            return false;
        }

        String normalized = value.trim().toLowerCase(Locale.ROOT);
        if (isQqImageUrl(normalized)) {
            return true;
        }

        int queryStart = normalized.indexOf('?');
        String path = queryStart < 0 ? normalized : normalized.substring(0, queryStart);
        if (hasAnimatedExtension(path)) {
            return true;
        }
        if (queryStart < 0) {
            return isAnimatedFormat(normalized);
        }

        String[] parameters = normalized.substring(queryStart + 1).split("&");
        for (String parameter : parameters) {
            int separator = parameter.indexOf('=');
            if (separator < 0) {
                continue;
            }

            String key = decode(parameter.substring(0, separator));
            String parameterValue = decode(parameter.substring(separator + 1));
            if ((key.equals("format") || key.equals("fm") || key.equals("type") || key.equals("mime"))
                    && isAnimatedFormat(parameterValue)) {
                return true;
            }
            if ((key.equals("name") || key.equals("filename") || key.equals("file"))
                    && hasAnimatedExtension(parameterValue)) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasAnimatedExtension(String value) {
        return value.endsWith(".gif") || value.endsWith(".webp") || value.endsWith(".apng");
    }

    private static boolean isAnimatedFormat(String value) {
        return value.equals("gif") || value.equals("webp") || value.equals("apng")
                || value.equals("image/gif") || value.equals("image/webp") || value.equals("image/apng");
    }

    private static boolean isQqImageUrl(String value) {
        try {
            URI uri = URI.create(value);
            String host = uri.getHost();
            if (host == null) {
                return false;
            }

            return (host.equals("multimedia.nt.qq.com.cn") && "/download".equals(uri.getPath()))
                    || host.equals("gchat.qpic.cn");
        } catch (IllegalArgumentException ignored) {
            return false;
        }
    }

    private static String decode(String value) {
        try {
            return URLDecoder.decode(value, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException ignored) {
            return value;
        }
    }
}
