package net.red.jpeg.client;

import foundry.veil.api.client.render.VeilRenderSystem;
import foundry.veil.api.client.render.shader.program.ShaderProgram;
import foundry.veil.api.event.VeilRenderLevelStageEvent;
import foundry.veil.platform.VeilEventPlatform;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.util.Identifier;

import static org.lwjgl.opengl.GL42C.*;
import static org.lwjgl.opengl.GL43C.glDispatchCompute;

public final class DctCompress {
    private static final Identifier SHADER = JpegClient.id("dct");

    public static boolean enabled = true;
    public static int quality = 80;
    public static int blockSize = 8;

    private DctCompress() {}

    public static void init() {}

    public static void run() {
        if (!VeilRenderSystem.computeSupported()) {
            return;
        }

        ShaderProgram shader = VeilRenderSystem.renderer().getShaderManager().getShader(SHADER);
        if (shader == null || !shader.isCompute()) {
            return;
        }

        Framebuffer fbo = MinecraftClient.getInstance().getFramebuffer();
        int w = fbo.textureWidth;
        int h = fbo.textureHeight;
        int bs = Math.clamp(blockSize, 2, 64);

        shader.getUniformSafe("Quality").setInt(quality);
        shader.getUniformSafe("BlockSize").setInt(bs);
        shader.bind();

        glBindImageTexture(0, fbo.getColorAttachment(), 0, false, 0, GL_READ_WRITE, GL_RGBA8);
        glDispatchCompute((w + bs - 1) / bs, (h + bs - 1) / bs, 1);
        glMemoryBarrier(GL_SHADER_IMAGE_ACCESS_BARRIER_BIT | GL_TEXTURE_FETCH_BARRIER_BIT | GL_FRAMEBUFFER_BARRIER_BIT);
        glBindImageTexture(0, 0, 0, false, 0, GL_READ_WRITE, GL_RGBA8);

        ShaderProgram.unbind();
        fbo.beginWrite(false);
    }
}
