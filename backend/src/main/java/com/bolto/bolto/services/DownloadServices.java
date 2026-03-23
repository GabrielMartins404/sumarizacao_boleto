package com.bolto.bolto.services;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StreamUtils;
import com.bolto.bolto.domain.documento.Documento;
import com.bolto.bolto.services.interfaces.IDownloadServices;
import com.bolto.bolto.services.interfaces.IStorageServices;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DownloadServices implements IDownloadServices {
    private final IStorageServices storageServices;
    private final DocumentoServices documentoServices;

    @Transactional(readOnly = true)
    public String downloadUnitario(UUID id) {
        Documento documento = this.documentoServices.buscarDocumentoPorId(id);
        String urlMinio = storageServices.gerarUrlDownloadComNomePersonalizado(
                documento.getUrlArquivo(), // Ex: docs/uuid.pdf
                documento.getNomeModificado() // Ex: Vivo_Janeiro.pdf
        );

        return urlMinio;
    }

    @Transactional(readOnly = true)
    public void downloadEmMassa(List<UUID> ids, HttpServletResponse response) {

        // 1. Configura a resposta HTTP
        response.setContentType("application/zip");
        response.setHeader("Content-Disposition", "attachment; filename=\"boletos_renomeados.zip\"");

        List<Documento> documentos = this.documentoServices.buscarDocumentosPorIds(ids);

        // Try-with-resources: Garante que o ZIP fecha ao terminar
        try (ZipOutputStream zos = new ZipOutputStream(response.getOutputStream())) {

            for (Documento documento : documentos) {

                // A. Define o nome "Fantasia" do arquivo dentro do ZIP
                String nomeAmigavel = documento.getNomeModificado();

                // B. Abre a "mangueira" lá no MinIO
                // O try aqui garante que a conexão com o MinIO feche após cada arquivo
                try (InputStream minioStream = storageServices.getInputStream(documento.getUrlArquivo())) {

                    // C. Cria a entrada no ZIP
                    ZipEntry entry = new ZipEntry(nomeAmigavel);
                    zos.putNextEntry(entry);

                    // D. A Mágica: Copia da mangueira A (Minio) pra mangueira B (Zip)
                    // Sem carregar tudo na memória
                    StreamUtils.copy(minioStream, zos);

                    zos.closeEntry();
                } catch (Exception e) {
                    System.err.println(
                            "Falha ao adicionar documento " + documento.getId() + " ao ZIP: " + e.getMessage());
                    // Opcional: Criar um arquivo de texto "erro.txt" dentro do ZIP explicando
                }
            }

            zos.finish();

        } catch (IOException e) {
            throw new RuntimeException("Erro ao gerar ZIP", e);
        }
    }
}
