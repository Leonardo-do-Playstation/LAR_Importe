package com.lar.controllers;

import com.lar.storage.StorageService;
import com.lar.storage.StoredImage;

import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/imagens")
public class ImagemController {

    private final StorageService storageService;

    public ImagemController(StorageService storageService) {
        this.storageService = storageService;
    }

    @GetMapping("/{nomeArquivo:.+}")
    public ResponseEntity<byte[]> buscar(
            @PathVariable String nomeArquivo) {

        StoredImage imagem = storageService.download(nomeArquivo);

        MediaType mediaType;

        try {
            mediaType = MediaType.parseMediaType(imagem.contentType());
        } catch (Exception e) {
            mediaType = MediaType.APPLICATION_OCTET_STREAM;
        }

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header("X-Content-Type-Options", "nosniff")
                .cacheControl(
                        CacheControl.maxAge(365, TimeUnit.DAYS)
                                .cachePublic()
                                .immutable())
                .body(imagem.content());
    }
}
