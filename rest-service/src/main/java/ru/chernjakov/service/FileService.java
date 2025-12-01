package ru.chernjakov.service;

import org.springframework.core.io.FileSystemResource;
import ru.chernjakov.entity.AppDocument;
import ru.chernjakov.entity.AppPhoto;
import ru.chernjakov.entity.BinaryContent;

public interface FileService {
    AppDocument getDocument(String id);
    AppPhoto getPhoto(String id);
    FileSystemResource getFileSystemResource(BinaryContent binaryContent);
}
