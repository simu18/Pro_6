package ru.ifmo.se.service.dto;

import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;

public class ClientState {
    private final SocketChannel channel;
    private boolean isInitialized = false;
    private final ByteBuffer readBuffer;

    public ClientState(SocketChannel channel) {
        this.channel = channel;
        // A generous buffer size for receiving objects
        this.readBuffer = ByteBuffer.allocate(4096);
    }

    public SocketChannel getChannel() {
        return channel;
    }

    public boolean isInitialized() {
        return isInitialized;
    }

    public void setInitialized(boolean initialized) {
        isInitialized = initialized;
    }

    public ByteBuffer getReadBuffer() {
        return readBuffer;
    }
}