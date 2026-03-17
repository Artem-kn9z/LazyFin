package ru.chernjakov.service;

import ru.chernjakov.entity.AppDocument;
import ru.chernjakov.entity.AppPhoto;

public interface FileService {
    AppDocument getDocument(String id);
    AppPhoto getPhoto(String id);
}
