package org.polyfrost.chattweaks.features;

//? if = 1.8.9 {
/*import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
import org.polyfrost.chattweaks.util.ChatUtils;
import org.polyfrost.chattweaks.util.MessageMeta;

import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public final class ChatHistoryWriter {
    private record Saved(int fingerprint, long time, int count, byte[] json) {
    }

    private Map<Component, Saved> saved = new IdentityHashMap<>();
    @Nullable
    private Path writtenFile;
    private List<byte[]> written = List.of();

    public void write(Path file, List<ChatHistoryEntry> entries) throws IOException {
        Map<Component, Saved> current = new IdentityHashMap<>(entries.size());
        List<byte[]> lines = new ArrayList<>(entries.size());
        for (ChatHistoryEntry entry : entries) {
            Component message = entry.message();
            if (message == null) {
                lines.add(utf8("{\"session\":" + entry.sessionTime() + "}"));
                continue;
            }
            int fingerprint = ChatUtils.fingerprint(message);
            long time = message instanceof MessageMeta meta ? meta.chattweaks$getTime() : 0L;
            int count = message instanceof MessageMeta meta ? meta.chattweaks$getCount() : 0;
            Saved line = saved.get(message);
            if (line == null || line.fingerprint != fingerprint || line.time != time || line.count != count) {
                line = new Saved(fingerprint, time, count, encode(message, time, count));
            }
            current.put(message, line);
            lines.add(line.json);
        }
        saved = current;

        if (file.equals(writtenFile) && sameLines(lines, written) && Files.isRegularFile(file)) {
            return;
        }
        writtenFile = null;
        replace(file, lines);
        writtenFile = file;
        written = lines;
    }

    private static byte[] encode(Component message, long time, int count) {
        String json = Component.Serializer.toJson(message);
        StringBuilder out = new StringBuilder(json.length() + 48).append("{\"message\":").append(json);
        if (time != 0L) {
            out.append(",\"time\":").append(time);
            if (count > 1) {
                out.append(",\"count\":").append(count);
            }
        }
        return utf8(out.append('}').toString());
    }

    private static byte[] utf8(String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }

    private static boolean sameLines(List<byte[]> a, List<byte[]> b) {
        if (a.size() != b.size()) {
            return false;
        }
        for (int i = 0; i < a.size(); i++) {
            if (!Arrays.equals(a.get(i), b.get(i))) {
                return false;
            }
        }
        return true;
    }

    private static void replace(Path file, List<byte[]> lines) throws IOException {
        Files.createDirectories(file.getParent());
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");

        try (OutputStream out = new BufferedOutputStream(Files.newOutputStream(temp), 1 << 16)) {
            out.write(utf8("{\"version\":" + ChatHistoryStorage.FORMAT + ",\"entries\":["));
            for (int i = 0; i < lines.size(); i++) {
                if (i > 0) {
                    out.write(',');
                }
                out.write(lines.get(i));
            }
            out.write(utf8("]}"));
        }

        try {
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
*///?}
