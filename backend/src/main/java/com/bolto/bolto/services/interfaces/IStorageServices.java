package com.bolto.bolto.services.interfaces;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

public interface IStorageServices {
    String uploadFile(MultipartFile file, List<String> tiposPermitidos) throws IOException;
    String getFileUrl(String fileName);
    String gerarUrlDownloadComNomePersonalizado(String fileName, String nomeParaUsuario);
    InputStream getInputStream(String fileName);
    void deleteFile(String fileName);
}
