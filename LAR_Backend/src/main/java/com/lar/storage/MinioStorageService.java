
package com.lar.storage;

import io.minio.GetObjectArgs;
import io.minio.GetObjectResponse;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.StatObjectArgs;
import io.minio.StatObjectResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Service
public class MinioStorageService implements StorageService {

    @Value("${minio.endpoint}")
    private String endpoint;

    @Value("${minio.region:}")
    private String region;

    @Value("${minio.access-key}")
    private String accessKey;

    @Value("${minio.secret-key}")
    private String secretKey;

    @Value("${minio.bucket}")
    private String bucket;

    private MinioClient buildClient() {
        MinioClient.Builder builder = MinioClient.builder()
                .endpoint(endpoint)
                .credentials(accessKey, secretKey);

        if (region != null && !region.isBlank()) {
            builder.region(region);
        }

        return builder.build();
    }

    @Override
    public String upload(MultipartFile arquivo) {
        try {
            String nomeOriginal = StringUtils.cleanPath(
                    arquivo.getOriginalFilename() == null
                            ? "imagem"
                            : arquivo.getOriginalFilename());

            nomeOriginal = nomeOriginal.substring(
                    nomeOriginal.lastIndexOf('/') + 1);

            nomeOriginal = nomeOriginal.replaceAll(
                    "[^a-zA-Z0-9._-]", "_");

            String nomeArquivo = UUID.randomUUID()
                    + "-" + nomeOriginal;

            buildClient().putObject(
                    PutObjectArgs.builder()
                            .bucket(bucket)
                            .object(nomeArquivo)
                            .stream(
                                    arquivo.getInputStream(),
                                    arquivo.getSize(),
                                    -1)
                            .contentType(
                                    arquivo.getContentType() == null
                                            ? "application/octet-stream"
                                            : arquivo.getContentType())
                            .build());

            return "/api/imagens/"
                    + UriUtils.encodePathSegment(
                            nomeArquivo,
                            StandardCharsets.UTF_8);

        } catch (Exception e) {
            throw new RuntimeException(
                    "Erro ao enviar imagem: " + e.getMessage(), e);
        }
    }

    @Override
    public StoredImage download(String nomeArquivo) {
        String chave = normalizarNomeArquivo(nomeArquivo);

        try {
            MinioClient client = buildClient();

            StatObjectResponse metadata = client.statObject(
                    StatObjectArgs.builder()
                            .bucket(bucket)
                            .object(chave)
                            .build());

            try (GetObjectResponse objeto = client.getObject(
                    GetObjectArgs.builder()
                            .bucket(bucket)
                            .object(chave)
                            .build())) {

                String contentType = metadata.contentType();

                if (contentType == null || contentType.isBlank()) {
                    contentType = "application/octet-stream";
                }

                return new StoredImage(
                        objeto.readAllBytes(),
                        contentType);
            }

        } catch (Exception e) {
            throw new RuntimeException(
                    "Erro ao recuperar imagem do storage: "
                            + e.getMessage(), e);
        }
    }

    @Override
    public String publicUrl(String referenciaArmazenada) {
        if (referenciaArmazenada == null
                || referenciaArmazenada.isBlank()) {
            return null;
        }

        String semQuery = referenciaArmazenada.split("[?#]", 2)[0];

        String nomeArquivo = semQuery.substring(
                semQuery.lastIndexOf('/') + 1);

        if (nomeArquivo.isBlank()) {
            return null;
        }

        return "/api/imagens/"
                + UriUtils.encodePathSegment(
                        nomeArquivo,
                        StandardCharsets.UTF_8);
    }

    private String normalizarNomeArquivo(String nomeArquivo) {
        if (nomeArquivo == null || nomeArquivo.isBlank()) {
            throw new IllegalArgumentException(
                    "Nome de imagem inválido.");
        }

        String nome = UriUtils.decode(
                nomeArquivo,
                StandardCharsets.UTF_8);

        if (nome.contains("/")
                || nome.contains("\\")
                || nome.equals(".")
                || nome.equals("..")) {
            throw new IllegalArgumentException(
                    "Nome de imagem inválido.");
        }

        return nome;
    }

    @Override
    public void delete(String urlArquivo) {
        if (urlArquivo == null || urlArquivo.isBlank()) {
            return;
        }

        try {
            String nomeArquivo = urlArquivo.split("[?#]", 2)[0];

            nomeArquivo = nomeArquivo.substring(
                    nomeArquivo.lastIndexOf('/') + 1);

            nomeArquivo = normalizarNomeArquivo(nomeArquivo);

            buildClient().removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(bucket)
                            .object(nomeArquivo)
                            .build());

        } catch (Exception e) {
            System.err.println(
                    "Falha ao remover imagem do storage: "
                            + e.getMessage());
        }
    }
}
