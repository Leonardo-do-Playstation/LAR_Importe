package com.lar.storage;

import org.springframework.web.multipart.MultipartFile;

public interface StorageService {

    String upload(MultipartFile arquivo);

    StoredImage download(String nomeArquivo);

    String publicUrl(String referenciaArmazenada);

    void delete(String urlArquivo);
}
