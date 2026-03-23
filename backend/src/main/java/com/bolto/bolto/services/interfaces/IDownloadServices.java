package com.bolto.bolto.services.interfaces;

import java.util.List;
import java.util.UUID;

import jakarta.servlet.http.HttpServletResponse;

public interface IDownloadServices {
    String downloadUnitario(UUID id);

    void downloadEmMassa(List<UUID> ids, HttpServletResponse response);
}
