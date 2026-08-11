package com.affiliate.service.service;

import com.affiliate.service.dto.request.MediaFolderRequest;
import com.affiliate.service.dto.response.MediaFolderResponse;

import java.util.List;

public interface MediaFolderService {

    MediaFolderResponse createFolder(MediaFolderRequest request);

    MediaFolderResponse updateFolder(Long id, MediaFolderRequest request);

    void deleteFolder(Long id);

    MediaFolderResponse getFolder(Long id);

    List<MediaFolderResponse> getRootFolders();

    List<MediaFolderResponse> getSubfolders(Long parentId);
}
