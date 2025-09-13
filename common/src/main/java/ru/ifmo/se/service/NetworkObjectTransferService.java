package ru.ifmo.se.service;

import java.io.*;

/**
 * A generic class for serializing and deserializing objects for network communication.
 * It is designed to be used on both the client and server sides.
 *
 * @param <T> The type of object to be serialized and deserialized.
 */
public class NetworkObjectTransferService<T extends Serializable> {

    /**
     * Serializes an object into a byte array.
     *
     * @param object The object to serialize.
     * @return A byte array representing the serialized object.
     * @throws IOException if an I/O error occurs during serialization.
     */
    public byte[] serialize(T object) throws IOException {
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
             ObjectOutputStream oos = new ObjectOutputStream(bos)) {
            oos.writeObject(object);
            return bos.toByteArray();
        }
    }

    /**
     * Deserializes a byte array into an object.
     *
     * @param data The byte array to deserialize.
     * @return The deserialized object.
     * @throws IOException            if an I/O error occurs during deserialization.
     * @throws ClassNotFoundException if the class of the serialized object cannot be found.
     */
    @SuppressWarnings("unchecked")
    public T deserialize(byte[] data) throws IOException, ClassNotFoundException {
        try (ByteArrayInputStream bis = new ByteArrayInputStream(data);
             ObjectInputStream ois = new ObjectInputStream(bis)) {
            return (T) ois.readObject();
        }
    }
}