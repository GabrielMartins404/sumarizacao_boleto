package com.bolto.bolto.services;

import org.apache.tika.Tika;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.bolto.bolto.services.exceptions.BusinessRuleException;
import com.bolto.bolto.services.interfaces.IStorageServices;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;

import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StorageServices implements IStorageServices {

    private final S3Client s3Client;
    private final S3Presigner s3Presigner;
    private final Tika tika = new Tika();

    @Value("${minio.bucket-name}")
    private String bucketName;

    @Value("${minio.url}")
    private String minioUrl; // http://localhost:9000

    // Nova propriedade para controlar o modo
    @PostConstruct
    public void init() {
        try {
            // Tenta conectar no MinIO
            s3Client.headBucket(HeadBucketRequest.builder().bucket(bucketName).build());
            System.out.println("MinIO: Bucket '" + bucketName + "' encontrado.");
        } catch (NoSuchBucketException e) {
            System.out.println("MinIO: Criando bucket '" + bucketName + "'...");
            s3Client.createBucket(CreateBucketRequest.builder().bucket(bucketName).build());
            configurarPoliticaPublica(bucketName);
        } catch (Exception e) {
            System.err.println("ERRO: Não foi possível conectar ao MinIO. Ativando MODO LOCAL.");
            e.printStackTrace(); // Opcional: ver o erro no log
        }
    }

    private void configurarPoliticaPublica(String bucketName) {
        String policy = """
                {
                  "Version": "2012-10-17",
                  "Statement": [
                    {
                      "Effect": "Allow",
                      "Principal": "*",
                      "Action": "s3:GetObject",
                      "Resource": "arn:aws:s3:::%s/*"
                    }
                  ]
                }
                """.formatted(bucketName);

        s3Client.putBucketPolicy(PutBucketPolicyRequest.builder()
                .bucket(bucketName)
                .policy(policy)
                .build());
        System.out.println("Política pública configurada para o bucket '" + bucketName + "'.");
    }

    @Override
    public String uploadFile(MultipartFile file, List<String> tiposPermitidos) throws IOException {
        // 1. Detecção (Mantida igual)
        String mimeTypeReal;
        try (InputStream stream = file.getInputStream()) {
            mimeTypeReal = tika.detect(stream);
        }

        if (!tiposPermitidos.contains(mimeTypeReal)) {
            throw new BusinessRuleException("Arquivo inválido. Tipo real: " + mimeTypeReal);
        }

        String pasta = mimeTypeReal.equals("application/pdf") ? "docs/" : "imagens/";
        String fileName = pasta + UUID.randomUUID().toString() + "-" + file.getOriginalFilename();

        // 2. Decisão: Salvar no Local ou no MinIO
        salvarNoMinio(file, fileName, mimeTypeReal);

        return fileName;
    }

    private void salvarNoMinio(MultipartFile file, String fileName, String contentType) throws IOException {
        PutObjectRequest putOb = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(fileName)
                .contentType(contentType)
                .build();
        s3Client.putObject(putOb, RequestBody.fromInputStream(file.getInputStream(), file.getSize()));
    }

    @Override
    public String getFileUrl(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return null;
        }
        return String.format("%s/%s/%s", minioUrl, bucketName, fileName);
    }

    @Override
    public String gerarUrlDownloadComNomePersonalizado(String nomeNoBucket, String nomeParaUsuario) {
        try {
            // 1. Define a requisição de GET com o override de Content-Disposition
            GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(nomeNoBucket)
                    // Aqui é forçado o download com o nome personalizado
                    .responseContentDisposition("attachment; filename=\"" + nomeParaUsuario + "\"")
                    .build();

            // 2. Define as regras de assinatura (duração)
            GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                    .signatureDuration(Duration.ofHours(1)) // Link válido por 1h
                    .getObjectRequest(getObjectRequest)
                    .build();

            // 3. Gera a URL
            PresignedGetObjectRequest presignedRequest = s3Presigner.presignGetObject(presignRequest);

            return presignedRequest.url().toString();

        } catch (Exception e) {
            throw new RuntimeException("Erro ao gerar URL assinada no S3", e);
        }
    }

    @Override
    public InputStream getInputStream(String fileName) {
        try {

            // 2. Se for MinIO/S3, abre a stream da rede
            // O AWS SDK retorna um ResponseInputStream, que é filho de InputStream
            return s3Client.getObject(GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(fileName)
                    .build());

        } catch (Exception e) {
            throw new RuntimeException("Erro ao obter fluxo do arquivo: " + fileName, e);
        }
    }

    @Override
    public void deleteFile(String fileName) {
        DeleteObjectRequest deleteObjectRequest = DeleteObjectRequest.builder()
                .bucket(bucketName)
                .key(fileName)
                .build();
        s3Client.deleteObject(deleteObjectRequest);
    }
}