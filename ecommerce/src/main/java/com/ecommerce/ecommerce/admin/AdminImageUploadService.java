package com.ecommerce.ecommerce.admin;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.ecommerce.ecommerce.web.Messages;

@Service
public class AdminImageUploadService {

	private static final long MAX_BYTES = 5L * 1024 * 1024;

	private static final Set<String> ALLOWED_EXT = Set.of(".jpg", ".jpeg", ".png", ".gif", ".webp");

	private final Path root;

	public AdminImageUploadService(@Value("${app.upload.dir:./data/uploads}") String uploadDir) throws IOException {
		this.root = Path.of(uploadDir).toAbsolutePath().normalize();
		Files.createDirectories(this.root);
	}

	/**
	 * Saves the file under {@code /uploads/…} and returns that public path (suitable for storing in {@code imageUrl}).
	 */
	public String store(MultipartFile file) {
		if (file == null || file.isEmpty()) {
			throw new InvalidImageUploadException(Messages.INVALID_IMAGE_EMPTY);
		}
		if (file.getSize() > MAX_BYTES) {
			throw new InvalidImageUploadException(Messages.INVALID_IMAGE_TOO_LARGE);
		}
		String ext = safeExtension(file.getOriginalFilename(), file.getContentType());
		if (ext == null) {
			throw new InvalidImageUploadException(Messages.INVALID_IMAGE_TYPE);
		}
		String name = UUID.randomUUID() + ext;
		Path target = root.resolve(name).normalize();
		if (!target.startsWith(root)) {
			throw new InvalidImageUploadException(Messages.INVALID_IMAGE_TYPE);
		}
		try (InputStream in = file.getInputStream()) {
			Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			try {
				Files.deleteIfExists(target);
			} catch (IOException ignored) {
				// best effort cleanup
			}
			throw new InvalidImageUploadException(Messages.INVALID_IMAGE_STORE_FAILED);
		}
		return "/uploads/" + name;
	}

	private static String safeExtension(String originalFilename, String contentType) {
		String ext = extensionFromFilename(originalFilename);
		if (ext != null && ALLOWED_EXT.contains(ext)) {
			return normalizeExt(ext);
		}
		return extensionFromContentType(contentType);
	}

	private static String extensionFromFilename(String originalFilename) {
		if (originalFilename == null || originalFilename.isBlank()) {
			return null;
		}
		String name = originalFilename.trim();
		int slash = Math.max(name.lastIndexOf('/'), name.lastIndexOf('\\'));
		if (slash >= 0) {
			name = name.substring(slash + 1);
		}
		int dot = name.lastIndexOf('.');
		if (dot < 0 || dot == name.length() - 1) {
			return null;
		}
		return name.substring(dot).toLowerCase(Locale.ROOT);
	}

	private static String extensionFromContentType(String contentType) {
		if (contentType == null || contentType.isBlank()) {
			return null;
		}
		String ct = contentType.toLowerCase(Locale.ROOT).split(";")[0].trim();
		return switch (ct) {
			case "image/jpeg", "image/jpg" -> ".jpg";
			case "image/png" -> ".png";
			case "image/gif" -> ".gif";
			case "image/webp" -> ".webp";
			default -> null;
		};
	}

	private static String normalizeExt(String ext) {
		if (".jpeg".equals(ext)) {
			return ".jpg";
		}
		return ext;
	}
}
