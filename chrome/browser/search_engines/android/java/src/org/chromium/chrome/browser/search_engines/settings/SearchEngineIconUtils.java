// Copyright 2026 The Chromium Authors
// Use of this source code is governed by a BSD-style license that can be
// found in the LICENSE file.

package org.chromium.chrome.browser.search_engines.settings;

import android.content.Context;
import android.graphics.Bitmap;
import android.widget.ImageView;

import org.chromium.base.Callback;
import org.chromium.build.annotations.NullMarked;
import org.chromium.build.annotations.Nullable;
import org.chromium.chrome.browser.search_engines.R;
import org.chromium.chrome.browser.ui.favicon.FaviconUtils;
import org.chromium.components.favicon.LargeIconBridge;
import org.chromium.ui.modelutil.PropertyModel;
import org.chromium.ui.modelutil.PropertyModel.WritableObjectPropertyKey;
import org.chromium.url.GURL;

import java.util.Map;

/** Utilities for fetching search engine icons. */
@NullMarked
public class SearchEngineIconUtils {

    /**
     * Updates the provided ImageView with the Search Engine icon. It checks the cache (if exists),
     * built-in resources, and falls back to fetching from the Google Server.
     *
     * @param context Context for resources.
     * @param logoView The ImageView to update.
     * @param builtInIcon The built-in icon for the search engine, if available.
     * @param pageUrl The web page URL associated with the search engine. This is used to query the
     *     local database or Google Favicon Server for the site's icon.
     * @param largeIconBridge The bridge to fetch icons.
     * @param iconCache Optional: A map to store/retrieve fetched bitmaps.
     */
    public static void updateIcon(
            Context context,
            ImageView logoView,
            @Nullable Bitmap builtInIcon,
            GURL pageUrl,
            LargeIconBridge largeIconBridge,
            @Nullable Map<GURL, Bitmap> iconCache) {
        if (getIconFromCacheOrBuiltIn(builtInIcon, pageUrl, iconCache, logoView::setImageBitmap)) {
            return;
        }

        // FlyWeb A1: no network for logos (Google's favicon server, t0.gstatic.com). Engines without
        // a built-in icon keep the generic favicon.
        int uiElementSizeInPx =
                context.getResources().getDimensionPixelSize(R.dimen.search_engine_favicon_size);
        logoView.setImageBitmap(
                FaviconUtils.createGenericFaviconBitmap(context, uiElementSizeInPx, null));

    }

    /**
     * Updates the provided PropertyModel with the Search Engine icon. It checks the cache (if
     * exists), built-in resources, and falls back to fetching from the Google Server.
     *
     * @param context Context for resources.
     * @param model The PropertyModel to update.
     * @param propertyKey The key for the icon property in the model.
     * @param builtInIcon The built-in icon for the search engine, if available.
     * @param pageUrl The web page URL associated with the search engine. This is used to query the
     *     local database or Google Favicon Server for the site's icon.
     * @param largeIconBridge The bridge to fetch icons.
     * @param iconCache Optional: A map to store/retrieve fetched bitmaps.
     */
    public static void updateIcon(
            Context context,
            PropertyModel model,
            WritableObjectPropertyKey<Bitmap> propertyKey,
            @Nullable Bitmap builtInIcon,
            GURL pageUrl,
            LargeIconBridge largeIconBridge,
            @Nullable Map<GURL, Bitmap> iconCache) {
        if (getIconFromCacheOrBuiltIn(
                builtInIcon, pageUrl, iconCache, (bitmap) -> model.set(propertyKey, bitmap))) {
            return;
        }

        // FlyWeb A1: no network for logos (Google's favicon server, t0.gstatic.com). Engines without
        // a built-in icon keep the generic favicon.
        int uiElementSizeInPx =
                context.getResources().getDimensionPixelSize(R.dimen.search_engine_favicon_size);
        model.set(
                propertyKey,
                FaviconUtils.createGenericFaviconBitmap(context, uiElementSizeInPx, null));

    }

    private static boolean getIconFromCacheOrBuiltIn(
            @Nullable Bitmap builtInIcon,
            GURL pageUrl,
            @Nullable Map<GURL, Bitmap> iconCache,
            Callback<Bitmap> callback) {
        if (iconCache != null && iconCache.containsKey(pageUrl)) {
            callback.onResult(iconCache.get(pageUrl));
            return true;
        }

        if (builtInIcon != null) {
            if (iconCache != null) {
                iconCache.put(pageUrl, builtInIcon);
            }
            callback.onResult(builtInIcon);
            return true;
        }
        return false;
    }
}
