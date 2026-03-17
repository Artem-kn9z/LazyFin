package ru.chernjakov.service.impl;

import lombok.extern.log4j.Log4j;
import org.springframework.stereotype.Service;
import ru.chernjakov.entity.AppDocument;
import ru.chernjakov.entity.AppPhoto;
import ru.chernjakov.repository.AppDocumentRepository;
import ru.chernjakov.repository.AppPhotoRepository;
import ru.chernjakov.service.FileService;
import ru.chernjakov.utils.CryptoTool;

@Log4j
@Service
public class FileServiceImpl implements FileService {
    private final AppDocumentRepository appDocumentRepo;
    private final AppPhotoRepository appPhotoRepo;
    private final CryptoTool cryptoTool;
    

    public FileServiceImpl(AppDocumentRepository appDocumentRepo,
                           AppPhotoRepository appPhotoRepo,
                           CryptoTool cryptoTool) {
        this.appDocumentRepo = appDocumentRepo;
        this.appPhotoRepo = appPhotoRepo;
        this.cryptoTool = cryptoTool;
    }

    @Override
    public AppDocument getDocument(String hash) {
        var id = cryptoTool.idOf(hash);
        if (id == null) {
            return null;
        }
        return appDocumentRepo.findById(id).orElse(null);
    }

    @Override
    public AppPhoto getPhoto(String hash) {
        var id = cryptoTool.idOf(hash);
        if (id == null) {
            return null;
        }
        log.debug("Id = " + id);
        return appPhotoRepo.findById(id).orElse(null);
    }
}
