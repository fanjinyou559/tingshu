package com.atguigu.tingshu.album.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileUploadService {
    /**
     * 文件上传
     * @param file
     * @return 文件地址
     */
    String fileUpload(MultipartFile file);

}
