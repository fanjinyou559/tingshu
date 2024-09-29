package com.atguigu.tingshu.album.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import com.atguigu.tingshu.album.service.FileUploadService;
import com.atguigu.tingshu.album.config.MinioConstantProperties;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;

@Slf4j
@Service
public class FileUploadServiceImpl implements FileUploadService {

    @Autowired
    private MinioClient minioClient;
    @Autowired
    private MinioConstantProperties props;
    /**
     * 将文件上传到Minio中
     * @param file
     * @return 文件地址
     */
    @Override
    public String fileUpload(MultipartFile file) {
        String objectName = null;
        try {
            // 1. 校验文件格式是否合法
            BufferedImage read = ImageIO.read(file.getInputStream());
            if (read == null){
                throw new RuntimeException("图片格式非法!");
            }
            // 2. 拼接唯一文件路径  http://bucketName/上传日期/唯一字符串/文件后缀
            String date = DateUtil.today();
            String fileName = IdUtil.randomUUID();
            String extName = FileUtil.extName(file.getOriginalFilename()); // png jpg
            objectName = "/"+date+"/"+fileName+"."+extName;
            // 3. 将文件上传到Minio中
            minioClient.putObject(
                    PutObjectArgs.builder().bucket(props.getBucketName()).object(objectName).stream(
                            file.getInputStream(),file.getSize(), -1)
                            .contentType(file.getContentType())
                            .build());
        } catch (Exception e) {
            log.error("[专辑服务文件上传接口]: 图片格式错误! ", e);
            throw new RuntimeException(e);
        }
        // 4. 把文件地址返回
        return props.getEndpointUrl()+"/"+props.getBucketName()+objectName;
    }
}
