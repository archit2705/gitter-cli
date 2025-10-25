package com.example.gitter.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class JsonUtils {
    private static final ObjectMapper mapper = new ObjectMapper();

    //generic method fetch json from files and cast into the desired data class
    public static <T> T read(Path path, TypeReference<T> typeRef, T defaultValue) throws IOException {
        if (!Files.exists(path)) return defaultValue;
        String json = Files.readString(path).trim();
        if (json.isEmpty()) return defaultValue;
        return mapper.readValue(json, typeRef);
    }

    //writes as json in the given path, also creates directories if they don't exist
    public static void write(Path path, Object data) throws IOException {
        Files.createDirectories(path.getParent());
        String json = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(data);
        Files.writeString(path, json);
    }

    /**
     * Converts an object to JSON bytes
     * 
     * @param object The object to convert
     * @return JSON representation as byte array
     * @throws IOException if conversion fails
     */
    public static byte[] toJsonBytes(Object object) throws IOException {
        return mapper.writeValueAsBytes(object);
    }

    /**
     * Converts JSON bytes to an object of the specified class
     * 
     * @param jsonBytes The JSON bytes to convert
     * @param clazz The target class
     * @param <T> The type of the target class
     * @return Object of the specified class
     * @throws IOException if conversion fails
     */
    public static <T> T fromJsonBytes(byte[] jsonBytes, Class<T> clazz) throws IOException {
        return mapper.readValue(jsonBytes, clazz);
    }

}
