package com.framework.backend.controller;

import com.framework.backend.attachment.entity.Attachment;
import com.framework.backend.attachment.service.AttachmentService;
import com.framework.backend.attachment.service.FileOperator;
import com.framework.backend.util.MinIoUtil;
import java.util.List;

import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author fuCong
 * @version 1.0.0 @Description 不受权限控制文件上传接口
 * @createTime 2022-06-13 12:39:00
 */
@RestController
@RequestMapping("/file")
public class FileController {
  @Autowired private AttachmentService attachmentService;
  @Resource(name = "${base.utility.file.operator}")
  FileOperator fileOperator;

  /**
   * 上传文件
   *
   * @param file
   * @return
   */
  @PostMapping("/upload")
  public Object uploadFile(MultipartFile file) {
    String fileId = fileOperator.upload(file, "album");
    Attachment attachment = attachmentService.getById(fileId);
    if(attachment == null){
      return "文件不存在";
    }
    return attachment.getFullPath();
  }
}
