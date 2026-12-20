package EXPENSE_SERVICE.expense_service.services;

import lombok.AllArgsConstructor;
import org.apache.tika.Tika;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.FileNotFoundException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import java.io.IOException;
import java.util.Map;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;

import javax.naming.spi.ResolveResult;

@Service
@AllArgsConstructor
public class ReceiptStorageService {
    private static final long MAX_FILE_SIZE=5*1024*1024;

    private static final Map<String, String> ALLOWED_TYPES = Map.of(
            "application/pdf", "application/pdf",
            "image/jpeg", "image/jpeg",
            "image/png", "image/png"
    );
    private final Path storageLocation=Paths.get("uploads","receipts").toAbsolutePath()
            .normalize();

    private final Tika tika =new Tika();
    public void validateFile(MultipartFile file) throws IOException {
        if (file==null || file.isEmpty()){
            throw new IllegalArgumentException("File cannot be empty");
        }
        if (file.getSize()>MAX_FILE_SIZE){
            throw new IllegalArgumentException("File size exceeds 5 MB");
        }

        String detectedType=tika.detect(file.getInputStream());
        if (!ALLOWED_TYPES.containsKey(detectedType)) {
            throw new IllegalArgumentException("Unsupported file type");
        }

        String declaredType = file.getContentType();

        if (!detectedType.equals(declaredType)) {
            throw new IllegalArgumentException("File content does not match declared type");
        }
    }
    public String storeFile(MultipartFile file) throws IOException{
        validateFile(file);
        Files.createDirectories(storageLocation);
        String extension = switch (file.getContentType()) {
            case "application/pdf" -> ".pdf";
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            default -> throw new IllegalArgumentException("Unsupported file type");
        };
        String generatedFileName=UUID.randomUUID()+extension;
        Path destination=storageLocation.resolve(generatedFileName).normalize();
        if (!destination.startsWith(storageLocation)) {
            throw new SecurityException("Invalid file path");
        }

        // Save actual file contents
        Files.copy(file.getInputStream(), destination);

        return destination.toString();
    }

    public void deleteFile(String filePath) throws IOException{
        Path path=Paths.get(filePath).toAbsolutePath().normalize();
        if (!path.startsWith(storageLocation)){
            throw new SecurityException("Invalid file path");
        }
        Files.deleteIfExists(path);
    }

    public Resource loadFile(String filePath) throws IOException{
        Path path=Paths.get(filePath).toAbsolutePath().normalize();
        if (!path.startsWith(storageLocation)){
            throw new SecurityException("Invalid file path");
        }
        if (!Files.exists(path) || !Files.isReadable(path)){
            throw new FileNotFoundException("Receipt file not found");
        }
        return new UrlResource(path.toUri());
    }
}
