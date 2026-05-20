package me.autom.uarfixer;

import dev.norska.niridiumcolorapi.IridiumColorAPI;
import org.bukkit.plugin.java.JavaPlugin;
import xyz.jpenilla.reflectionremapper.ReflectionRemapper;
import xyz.jpenilla.reflectionremapper.proxy.ReflectionProxyFactory;
import xyz.jpenilla.reflectionremapper.proxy.annotation.*;

import java.util.Date;
import java.util.UUID;

public final class UARFixerPlugin extends JavaPlugin {
    @Override
    public void onEnable() {
        Object currentVersion = Reflection.SHARED_CONSTANTS.getCurrentVersion();

        Object worldVersion = Reflection.WORLD_VERSION_SIMPLE.construct(
                UUID.randomUUID().toString().replaceAll("-", ""),
                "1.26.1",
                Reflection.WORLD_VERSION_SIMPLE.getDataVersion(currentVersion),
                Reflection.WORLD_VERSION_SIMPLE.getProtocolVersion(currentVersion),
                Reflection.WORLD_VERSION_SIMPLE.getResourcePackVersion(currentVersion),
                Reflection.WORLD_VERSION_SIMPLE.getDatapackVersion(currentVersion),
                Reflection.WORLD_VERSION_SIMPLE.getBuildTime(currentVersion),
                Reflection.WORLD_VERSION_SIMPLE.getStable(currentVersion)
        );

        Reflection.SHARED_CONSTANTS.setCurrentVersion(worldVersion);
        IridiumColorAPI.process("");
        Reflection.SHARED_CONSTANTS.setCurrentVersion(currentVersion);
    }

    @Proxies(className = "net.minecraft.WorldVersion$Simple")
    private interface WorldVersionSimpleProxy {
        @ConstructorInvoker
        Object construct(
                String id,
                String name,
                @Type(className = "net.minecraft.world.level.storage.DataVersion") Object dataVersion,
                int protocolVersion,
                @Type(className = "net.minecraft.server.packs.metadata.pack.PackFormat") Object resourcePackVersion,
                @Type(className = "net.minecraft.server.packs.metadata.pack.PackFormat") Object datapackVersion,
                Date buildTime,
                boolean stable
        );

        @FieldGetter("dataVersion")
        Object getDataVersion(Object instance);

        @FieldGetter("protocolVersion")
        int getProtocolVersion(Object instance);

        @FieldGetter("resourcePackVersion")
        Object getResourcePackVersion(Object instance);

        @FieldGetter("datapackVersion")
        Object getDatapackVersion(Object instance);

        @FieldGetter("buildTime")
        Date getBuildTime(Object instance);

        @FieldGetter("stable")
        boolean getStable(Object instance);
    }

    @Proxies(className = "net.minecraft.SharedConstants")
    private interface SharedConstantsProxy {
        @Static
        @FieldGetter("CURRENT_VERSION")
        Object getCurrentVersion();

        @Static
        @FieldSetter("CURRENT_VERSION")
        void setCurrentVersion(Object currentVersion);
    }

    public static final class Reflection {
        private static final SharedConstantsProxy SHARED_CONSTANTS;
        private static final WorldVersionSimpleProxy WORLD_VERSION_SIMPLE;

        static {
            final ReflectionRemapper reflectionRemapper = ReflectionRemapper.forReobfMappingsInPaperJar();
            final ReflectionProxyFactory reflectionProxyFactory = ReflectionProxyFactory.create(reflectionRemapper, Reflection.class.getClassLoader());

            SHARED_CONSTANTS = reflectionProxyFactory.reflectionProxy(SharedConstantsProxy.class);
            WORLD_VERSION_SIMPLE = reflectionProxyFactory.reflectionProxy(WorldVersionSimpleProxy.class);
        }
    }
}