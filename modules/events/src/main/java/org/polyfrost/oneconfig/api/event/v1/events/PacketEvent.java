package org.polyfrost.oneconfig.api.event.v1.events;

public abstract class PacketEvent extends Event.Cancellable {
    private final Object packet;

    public PacketEvent(Object packet) {
        this.packet = packet;
    }

    /**
     * Posted once for every packet the client sends, right before it goes out. Packets sent by the
     * integrated server are not included.
     * <p>
     * Handlers run on the thread that sends the packet. That is usually the client thread, but login
     * packets and keep-alive replies, for example, can be sent from network threads.
     * <p>
     * Cancelling drops the packet, and a callback passed along with it never runs. Packets the
     * connection depends on are still posted, but cancelling them has no effect:
     * <ul>
     *     <li>everything sent before the player joins or while the server reconfigures the client</li>
     *     <li>replies to keep-alives, pings, and rejected inventory clicks</li>
     *     <li>on versions above 1.8.9, chat messages, signed commands, and chat and chunk
     *     acknowledgements, because the server tracks these in order</li>
     * </ul>
     * To stop a chat message on any version, cancel {@link ChatEvent.Send} instead. It is posted
     * before the message is signed.
     */
    public static final class Send extends PacketEvent {
        public Send(Object packet) {
            super(packet);
        }
    }

    public static final class Receive extends PacketEvent {
        public Receive(Object packet) {
            super(packet);
        }
    }

    /**
     * This is a Duck method because Minecraft versions differ
     * <br> It returns the {@code Packet} of the running Minecraft version
     */
    @SuppressWarnings("unchecked")
    public <T> T getPacket() {
        return (T) packet;
    }

    public Object component1() {
        return packet;
    }
}
