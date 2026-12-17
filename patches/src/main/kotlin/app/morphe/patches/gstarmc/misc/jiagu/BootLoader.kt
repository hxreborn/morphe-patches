/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.gstarmc.misc.jiagu

internal val bootLoaderSmali = """
    .method static hx()V
        .registers 5
        :try_start_0
        sget-object v0, Lcom/stub/StubApp;->d:Landroid/content/Context;
        invoke-virtual {v0}, Landroid/content/Context;->getAssets()Landroid/content/res/AssetManager;
        move-result-object v0
        const-string v1, "h"
        invoke-virtual {v0, v1}, Landroid/content/res/AssetManager;->open(Ljava/lang/String;)Ljava/io/InputStream;
        move-result-object v0
        new-instance v1, Ljava/io/ByteArrayOutputStream;
        invoke-direct {v1}, Ljava/io/ByteArrayOutputStream;-><init>()V
        const/16 v2, 0x2000
        new-array v2, v2, [B
        :goto_0
        invoke-virtual {v0, v2}, Ljava/io/InputStream;->read([B)I
        move-result v3
        const/4 v4, 0x0
        if-lez v3, :cond_0
        invoke-virtual {v1, v2, v4, v3}, Ljava/io/ByteArrayOutputStream;->write([BII)V
        goto :goto_0
        :cond_0
        invoke-virtual {v0}, Ljava/io/InputStream;->close()V
        new-instance v0, Ldalvik/system/InMemoryDexClassLoader;
        invoke-virtual {v1}, Ljava/io/ByteArrayOutputStream;->toByteArray()[B
        move-result-object v1
        invoke-static {v1}, Ljava/nio/ByteBuffer;->wrap([B)Ljava/nio/ByteBuffer;
        move-result-object v1
        const-class v2, Lcom/stub/StubApp;
        invoke-virtual {v2}, Ljava/lang/Class;->getClassLoader()Ljava/lang/ClassLoader;
        move-result-object v2
        invoke-direct {v0, v1, v2}, Ldalvik/system/InMemoryDexClassLoader;-><init>(Ljava/nio/ByteBuffer;Ljava/lang/ClassLoader;)V
        const-string v1, "Boot"
        const/4 v2, 0x1
        invoke-static {v1, v2, v0}, Ljava/lang/Class;->forName(Ljava/lang/String;ZLjava/lang/ClassLoader;)Ljava/lang/Class;
        :try_end_0
        .catch Ljava/lang/Throwable; {:try_start_0 .. :try_end_0} :catch_0
        :goto_1
        return-void
        :catch_0
        move-exception v0
        goto :goto_1
    .end method
""".trimIndent()
