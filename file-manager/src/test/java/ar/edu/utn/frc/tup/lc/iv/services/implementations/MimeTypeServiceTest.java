package ar.edu.utn.frc.tup.lc.iv.services.implementations;

import ar.edu.utn.frc.tup.lc.iv.exceptions.CustomException;
import org.apache.tika.Tika;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MimeTypeServiceTest {

    private File tempFile;
    private MimeTypeService mimeTypeService;

    @BeforeEach
    public void setUp() throws IOException {
        mimeTypeService = new MimeTypeService();

        // Crear un archivo temporal
        tempFile = File.createTempFile("testfile", ".txt");
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("Contenido de prueba");
        }
    }

    @AfterEach
    public void tearDown() {
        // Eliminar el archivo temporal después de cada prueba
        if (tempFile.exists()) {
            tempFile.delete();
        }
    }

    @Test
    public void testGetMimeType_ValidFile() throws IOException {
        // Act
        String mimeType = mimeTypeService.getMimeType(tempFile);

        // Assert
        assertEquals("text/plain", mimeType);  // Comprobar el tipo MIME
    }

    @Test
    public void testGetMimeType_IOException() {
        // Eliminar el archivo antes de intentar obtener el tipo MIME para forzar un error
        if (tempFile.exists()) {
            tempFile.delete();
        }

        // Act & Assert
        IOException exception = assertThrows(IOException.class, () -> {
            mimeTypeService.getMimeType(tempFile);
        });

        assertEquals("Error while detecting MIME type", exception.getMessage());
    }
}
