/*
 * This file is part of OneConfig.
 * OneConfig - Next Generation Config Library for Minecraft: Java Edition
 * Copyright (C) 2021~2026 Polyfrost.
 *   <https://polyfrost.org> <https://github.com/Polyfrost/>
 *
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 *   OneConfig is licensed under the terms of version 3 of the GNU Lesser
 * General Public License as published by the Free Software Foundation, AND
 * under the Additional Terms Applicable to OneConfig, as published by Polyfrost,
 * either version 1.0 of the Additional Terms, or (at your option) any later
 * version.
 *
 *   This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * Lesser General Public License for more details.
 *
 *   You should have received a copy of the GNU Lesser General Public
 * License.  If not, see <https://www.gnu.org/licenses/>. You should
 * have also received a copy of the Additional Terms Applicable
 * to OneConfig, as published by Polyfrost. If not, see
 * <https://polyfrost.org/legal/oneconfig/additional-terms>
 */

package org.polyfrost.oneconfig.test.mixin;

import io.netty.channel.embedded.EmbeddedChannel;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.polyfrost.oneconfig.api.event.v1.EventManager;
import org.polyfrost.oneconfig.api.event.v1.events.PacketEvent;
import org.polyfrost.oneconfig.api.event.v1.invoke.EventHandler;

import static org.junit.jupiter.api.Assertions.assertEquals;

//? if > 1.8.9 {
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.ServerboundKeepAlivePacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
//?} else {
/*import net.minecraft.network.PacketFlow;
import net.minecraft.network.packet.c2s.play.KeepAliveC2SPacket;
import net.minecraft.network.packet.c2s.play.SelectSlotC2SPacket;
*///?}

class SendPacketEventTest {
    private final List<Packet<?>> posted = new ArrayList<>();
    private boolean cancel;
    private final EventHandler<PacketEvent.Send> handler = EventManager.register(PacketEvent.Send.class, event -> {
        posted.add(event.getPacket());
        event.cancelled = cancel;
    });

    @AfterEach
    void unregister() {
        EventManager.INSTANCE.unregister(handler);
    }

    // the 1.8.9 overload with a listener takes generic varargs
    @SuppressWarnings("unchecked")
    @Test
    void postsOncePerPacketForEveryOverload() throws Exception {
        Connection connection = connection(PacketFlow.CLIENTBOUND);
        Packet<?> queued = slotPacket();
        connection.send(queued);
        EmbeddedChannel channel = new EmbeddedChannel(connection);
        Packet<?> plain = slotPacket();
        connection.send(plain);
        Packet<?> withListener = slotPacket();
        connection.send(withListener, null);
        List<Packet<?>> expected = new ArrayList<>(List.of(queued, plain, withListener));
        //? if > 1.8.9 {
        Packet<?> unflushed = slotPacket();
        connection.send(unflushed, null, false);
        connection.flushChannel();
        expected.add(unflushed);
        //?}

        assertEquals(expected, posted);
        assertEquals(expected, sent(channel));
    }

    @Test
    void cancellingDropsThePacket() throws Exception {
        Connection connection = connection(PacketFlow.CLIENTBOUND);
        EmbeddedChannel channel = new EmbeddedChannel(connection);
        cancel = true;
        connection.send(slotPacket());

        assertEquals(List.of(), sent(channel));
    }

    @Test
    void cancellingKeepsPacketsTheConnectionNeeds() throws Exception {
        Connection connection = connection(PacketFlow.CLIENTBOUND);
        EmbeddedChannel channel = new EmbeddedChannel(connection);
        cancel = true;
        //~ if = 1.8.9 'ServerboundKeepAlivePacket' -> 'KeepAliveC2SPacket'
        Packet<?> keepAlive = new ServerboundKeepAlivePacket(1);
        connection.send(keepAlive);

        assertEquals(List.of(keepAlive), posted);
        assertEquals(List.of(keepAlive), sent(channel));
    }

    @Test
    void ignoresTheIntegratedServer() throws Exception {
        Connection connection = connection(PacketFlow.SERVERBOUND);
        EmbeddedChannel channel = new EmbeddedChannel(connection);
        cancel = true;
        Packet<?> packet = slotPacket();
        connection.send(packet);

        assertEquals(List.of(), posted);
        assertEquals(List.of(packet), sent(channel));
    }

    private static Connection connection(PacketFlow receiving) throws Exception {
        Connection connection = new Connection(receiving);
        //? if > 1.8.9 {
        Field listener = Connection.class.getDeclaredField("packetListener");
        listener.setAccessible(true);
        listener.set(connection, Proxy.newProxyInstance(
                PacketListener.class.getClassLoader(),
                new Class<?>[]{PacketListener.class},
                (proxy, method, args) -> method.getName().equals("protocol") ? ConnectionProtocol.PLAY : null));
        //?}
        return connection;
    }

    private static Packet<?> slotPacket() {
        //~ if = 1.8.9 'ServerboundSetCarriedItemPacket' -> 'SelectSlotC2SPacket'
        return new ServerboundSetCarriedItemPacket(1);
    }

    private static List<Object> sent(EmbeddedChannel channel) {
        channel.runPendingTasks();
        List<Object> sent = new ArrayList<>();
        for (Object message = channel.readOutbound(); message != null; message = channel.readOutbound()) {
            sent.add(message);
        }
        return sent;
    }
}
