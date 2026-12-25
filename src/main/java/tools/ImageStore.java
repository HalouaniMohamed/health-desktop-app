package tools;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import javafx.scene.image.Image;

/**
 * Saves the pictures of the products, events and users in one local folder.
 * Before, they went to a web server and to folders of one team member's PC.
 *
 * @author ALPHA
 */
public final class ImageStore {

    private static final Set<String> EXTENSIONS = Set.of("png", "jpg", "jpeg", "gif");

    private ImageStore() {
    }

    /**
     * Copies the picture with a new unique name, and returns this name.
     */
    public static String save(File picture) {
        String name = picture.getName();
        String extension = name.substring(name.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        if (!EXTENSIONS.contains(extension)) {
            throw new BusinessException("L'image doit être un fichier PNG, JPG ou GIF.");
        }
        String savedName = UUID.randomUUID() + "." + extension;
        try {
            Files.createDirectories(folder());
            Files.copy(picture.toPath(), folder().resolve(savedName));
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
        return savedName;
    }

    /**
     * Loads a saved picture, or the logo when there is none.
     */
    public static Image load(String savedName) {
        return load(savedName, "/images/logo-wide.png");
    }

    public static Image load(String savedName, String defaultPicture) {
        if (savedName != null && !savedName.isBlank()) {
            Path file = folder().resolve(savedName);
            if (Files.isRegularFile(file)) {
                return new Image(file.toUri().toString());
            }
        }
        return new Image(ImageStore.class.getResource(defaultPicture).toExternalForm());
    }

    private static Path folder() {
        return Path.of(Config.get("UPLOAD_DIR", "upload"));
    }
}
