package ru.chernjakov.service.impl;

import lombok.extern.log4j.Log4j;
import org.apache.commons.io.FileUtils;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Service;
import ru.chernjakov.entity.AppDocument;
import ru.chernjakov.entity.AppPhoto;
import ru.chernjakov.entity.BinaryContent;
import ru.chernjakov.repository.AppDocumentRepository;
import ru.chernjakov.repository.AppPhotoRepository;
import ru.chernjakov.service.FileService;

import java.io.File;
import java.io.IOException;

@Log4j
@Service
public class FileServiceImpl implements FileService {
    private final AppDocumentRepository appDocumentRepo;
    private final AppPhotoRepository appPhotoRepo;

    public FileServiceImpl(AppDocumentRepository appDocumentRepo, AppPhotoRepository appPhotoRepo) {
        this.appDocumentRepo = appDocumentRepo;
        this.appPhotoRepo = appPhotoRepo;
    }

    @Override
    public AppDocument getDocument(String docId) {
        //TODO добавить дешифрование хеш-строки
        var id = Long.parseLong(docId);
        return appDocumentRepo.findById(id).orElse(null);
    }

    @Override
    public AppPhoto getPhoto(String photoId) {
        //TODO добавить дешифрование хеш-строки
        var id = Long.parseLong(photoId);
        return appPhotoRepo.findById(id).orElse(null);
    }

    @Override
    public FileSystemResource getFileSystemResource(BinaryContent binaryContent) {
        try{
            //TODO добавитьгенерацию имени временного файла
            File temp = File.createTempFile("tempFile", "bin");
            temp.deleteOnExit();
            FileUtils.writeByteArrayToFile(temp, binaryContent.getFileAsArrayOfBytes());
            return new FileSystemResource(temp);
        } catch (IOException e) {
            log.error(e);
            return null;
        }
    }
}
