package ar.edu.utn.frc.tup.lc.iv.services.implementations;
import ar.edu.utn.frc.tup.lc.iv.dtos.FileDto;
import ar.edu.utn.frc.tup.lc.iv.entities.ArchiveEntity;
import ar.edu.utn.frc.tup.lc.iv.exceptions.CustomException;
import ar.edu.utn.frc.tup.lc.iv.models.ArchiveModel;
import ar.edu.utn.frc.tup.lc.iv.repositories.ArchiveRepositoryJpa;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.TestPropertySource;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@TestPropertySource(properties = {"app.file-storage-path=some/valid/path/"})  // Inyecta valor para pathFolder
class SaveFileServiceTest {

    @Autowired
    private SaveFileService saveFileService; // Este ya inyecta el valor de pathFolder automáticamente

    @MockBean
    private HashService hashService;

    @MockBean
    private ArchiveRepositoryJpa archiveRepositoryJpa;
    @MockBean
    private MimeTypeService mimeTypeService;

    @MockBean(name = "modelMapper")
    private ModelMapper modelMapper;

    @MockBean
    private FileSystemService fileSystemService;

    @BeforeEach
    void setUp() {
        // La configuración ya está hecha a través de @TestPropertySource para pathFolder
    }

    @Test
    void testSaveFile_ValidMd5() throws IOException {
        // Arrange
        FileDto fileDto = mock(FileDto.class);
        MultipartFile mockFile = mock(MultipartFile.class);
        when(fileDto.getFile()).thenReturn(mockFile);
        when(fileDto.getHashMd5()).thenReturn("validMd5Hash");
        when(mockFile.getOriginalFilename()).thenReturn("testfile.txt");
        when(mockFile.getBytes()).thenReturn(new byte[]{});
        when(hashService.checkMd5Hash(mockFile, "validMd5Hash")).thenReturn(true);
        when(archiveRepositoryJpa.findByHashSha256(anyString())).thenReturn(Optional.empty());
        when(mimeTypeService.getMimeType(any(File.class))).thenReturn("text/plain");  // Mockear el tipo MIME
        ArchiveModel archiveModel = new ArchiveModel();
        archiveModel.setId(UUID.randomUUID());

        when(modelMapper.map(any(ArchiveModel.class), eq(ArchiveEntity.class))).thenReturn(new ArchiveEntity());

        // Mock fileSystemService to avoid real file system access
        doNothing().when(fileSystemService).write(any(Path.class), any(byte[].class));
        doNothing().when(fileSystemService).createDirectories(any(Path.class));

        // Act
        UUID result = saveFileService.saveFile(fileDto);

        // Assert
        assertNotNull(result);
        verify(archiveRepositoryJpa, times(1)).save(any(ArchiveEntity.class));
        verify(fileSystemService, times(1)).write(any(Path.class), any(byte[].class));  // Verifying the interaction
    }

    @Test
    void testSaveFile_InvalidMd5() throws IOException {
        // Arrange
        FileDto fileDto = mock(FileDto.class);
        MultipartFile mockFile = mock(MultipartFile.class);
        when(fileDto.getFile()).thenReturn(mockFile);
        when(fileDto.getHashMd5()).thenReturn("invalidMd5Hash");
        when(hashService.checkMd5Hash(mockFile, "invalidMd5Hash")).thenReturn(false);

        // Act & Assert
        CustomException exception = assertThrows(CustomException.class, () -> saveFileService.saveFile(fileDto));
        assertEquals("The integrity of the file is compromised (MD5 mismatch)", exception.getMessage());
    }

    @Test
    void testSaveFile_InvalidSha256() throws IOException {
        // Arrange
        FileDto fileDto = mock(FileDto.class);
        MultipartFile mockFile = mock(MultipartFile.class);
        when(fileDto.getFile()).thenReturn(mockFile);
        when(fileDto.getHashSha256()).thenReturn("invalidSha256");
        when(hashService.checkSha256Hash(mockFile, "invalidSha256")).thenReturn(false);

        // Act & Assert
        CustomException exception = assertThrows(CustomException.class, () -> saveFileService.saveFile(fileDto));
        assertEquals("The integrity of the file is compromised (SHA-256 mismatch)", exception.getMessage());
    }

    @Test
    void testSaveFile_GenerateArchive_IOExceptionCreatingDirectories() throws IOException {
        // Arrange
        FileDto fileDto = mock(FileDto.class);
        MultipartFile mockFile = mock(MultipartFile.class);
        when(fileDto.getFile()).thenReturn(mockFile);
        when(mockFile.getOriginalFilename()).thenReturn("testfile.txt");
        when(mockFile.getBytes()).thenReturn(new byte[]{});

        doThrow(new IOException("Test IO Exception")).when(fileSystemService).createDirectories(any());

        when(archiveRepositoryJpa.findByHashSha256(anyString())).thenReturn(Optional.empty());

        // Act & Assert
        CustomException exception = assertThrows(CustomException.class, () -> saveFileService.saveFile(fileDto));
        assertEquals("Error while creating directories", exception.getMessage());
    }

    @Test
    void testSaveFile_GenerateArchive_IOExceptionWritingFile() throws IOException {
        // Arrange
        FileDto fileDto = mock(FileDto.class);
        MultipartFile mockFile = mock(MultipartFile.class);
        when(fileDto.getFile()).thenReturn(mockFile);
        when(mockFile.getOriginalFilename()).thenReturn("testfile.txt");
        when(mockFile.getBytes()).thenReturn(new byte[]{});

        doThrow(new IOException("Test IO Exception")).when(fileSystemService).write(any(), any());

        when(archiveRepositoryJpa.findByHashSha256(anyString())).thenReturn(Optional.empty());

        // Act & Assert
        CustomException exception = assertThrows(CustomException.class, () -> saveFileService.saveFile(fileDto));
        assertEquals("Error while saving the file", exception.getMessage());
    }

    @Test
    void testSaveFile_InvalidPath() {
        // Arrange
        FileDto fileDto = mock(FileDto.class);
        MultipartFile mockFile = mock(MultipartFile.class);
        when(fileDto.getFile()).thenReturn(mockFile);
        when(mockFile.getOriginalFilename()).thenReturn("testfile.txt");

        // Simulamos que el pathFolder es inválido
        saveFileService = new SaveFileService(hashService, archiveRepositoryJpa, modelMapper, fileSystemService,mimeTypeService);
        // Inyectar pathFolder inválido a través de @TestPropertySource o simulación en el contexto

        ArchiveModel archive = new ArchiveModel();

        // Act & Assert
        CustomException exception = assertThrows(CustomException.class, () -> saveFileService.saveFile(fileDto));
        assertEquals("Invalid path folder", exception.getMessage());
    }
}