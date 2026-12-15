package com.mora.backend.service;

import com.mora.backend.exception.*;
import com.mora.backend.model.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.*;
import org.springframework.web.multipart.MultipartFile;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;
import javax.imageio.ImageIO;

@Service @RequiredArgsConstructor
public class AvatarService {
    private final StorageService storage;
    @Value("${r2.public-url:}") private String publicUrl;

    static byte[] resize(MultipartFile file) {
        if (file.getSize() > 5L * 1024 * 1024) throw new AppException(ErrorCode.FILE_TOO_LARGE);
        try (var input = file.getInputStream(); var stream = ImageIO.createImageInputStream(input)) {
            var reader = ImageIO.getImageReaders(stream).next();
            try {
                reader.setInput(stream);
                String format = reader.getFormatName().toLowerCase(Locale.ROOT);
                if (!Set.of("jpeg", "png", "webp").contains(format)
                    || !("image/" + format).equalsIgnoreCase("image/jpg".equals(file.getContentType()) ? "image/jpeg" : file.getContentType()))
                    throw new AppException(ErrorCode.AVATAR_INVALID);
                int w = reader.getWidth(0), h = reader.getHeight(0);
                if (w < 1 || h < 1 || (long) w * h > 16000000 || Math.max(w,h) > 16384)
                    throw new AppException(ErrorCode.AVATAR_INVALID);
                int side = Math.min(w,h), x = (w-side)/2, y = (h-side)/2;
                var image = reader.read(0);
                var square = new BufferedImage(512, 512, BufferedImage.TYPE_INT_ARGB);
                var g = square.createGraphics();
                try {
                    g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                    g.drawImage(image, 0, 0, 512, 512, x, y, x+side, y+side, null);
                } finally { g.dispose(); }
                var out = new ByteArrayOutputStream();
                ImageIO.write(square, "png", out);
                return out.toByteArray();
            } finally { reader.dispose(); }
        } catch (IOException | RuntimeException e) {
            throw new AppException(ErrorCode.AVATAR_INVALID);
        }
    }

    public void replace(User user, MultipartFile file) {
        String prefix = publicUrl.replaceAll("/+$", "") + "/";
        String folder = "avatars/" + user.getId() + "/";
        String previous = user.getAvatarUrl();
        String key = folder + UUID.randomUUID() + ".png";
        if (file != null) {
            var bytes = resize(file);
            if (publicUrl.isBlank()) throw new AppException(ErrorCode.FILE_UPLOAD_FAILED);
            try { user.setAvatarUrl(storage.uploadFile(key, bytes, "image/png")); }
            catch (RuntimeException ex) { throw new AppException(ErrorCode.FILE_UPLOAD_FAILED); }
        } else user.setAvatarUrl(null);

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override public void afterCompletion(int status) {
                if (status == STATUS_ROLLED_BACK && file != null) storage.deleteFile(key);
                if (status == STATUS_COMMITTED && previous != null && previous.startsWith(prefix + folder)
                        && previous.substring((prefix + folder).length()).matches("[a-f0-9-]{36}[.]png"))
                    storage.deleteFile(previous.substring(prefix.length()));
            }
        });
    }
}
