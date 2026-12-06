package com.framework.backend.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.framework.backend.annotation.Log;
import com.framework.backend.common.MyPage;
import com.framework.backend.common.ResponseData;
import com.framework.backend.common.exception.BusinessException;
import com.framework.backend.common.result.ResponseResult;
import com.framework.backend.model.entity.Album;
import com.framework.backend.model.entity.Photo;
import com.framework.backend.service.AlbumService;
import com.framework.backend.service.PhotoService;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author fuCong
 * @version 1.0.0 @Description 相册管理接口
 * @createTime 2022-06-13 12:39:00
 */
@RestController
@RequestMapping("/album")
@ResponseResult
public class AlbumController {
  @Autowired AlbumService albumService;
  @Autowired PhotoService photoService;

  /**
   * 获取相册列表
   *
   * @param pageIndex
   * @param pageSize
   * @return
   */
  @GetMapping("/list")
  public MyPage<Album> getAlbumList(
      @RequestParam("pageIndex") int pageIndex, @RequestParam("pageSize") int pageSize) {
    return albumService.getAlbumList(pageIndex, pageSize);
  }

  /**
   * 新增相册
   *
   * @param album
   * @return
   */
  @PostMapping("/add")
  @Log(value = "添加相册", module = "相册管理")
  public String addAlbum(@RequestBody Album album) {
    albumService.addAlbum(album);
    return album.getId();
  }

  /**
   * 更新相册
   *
   * @param album
   */
  @PostMapping("/update")
  @Log(value = "更新相册", module = "相册管理")
  public void updateAlbum(@RequestBody Album album) {
    albumService.updateAlbum(album);
  }

  /**
   * 根据id删除相册
   *
   * @param id
   * @return
   */
  @DeleteMapping("/delete")
  @Log(value = "删除相册", module = "相册管理")
  public void deleteAlbum(@RequestParam("id") String id) {
    albumService.deleteAlbum(id);
  }

  /**
   * 新增照片
   *
   * @param files
   * @param albumId
   */
  @PostMapping("/photo/add")
  @Log(value = "新增照片", module = "相册管理")
  public void addPhoto(
      @RequestParam("files") MultipartFile[] files, @RequestParam("albumId") Integer albumId) {
    if (files == null || files.length == 0 || albumId == null) {
      throw new BusinessException("参数为空，上传失败！");
    }
    List<String> fileNames = minIoUtil.upload(files);
    List<Photo> photos = new ArrayList<>();
    if (fileNames.size() > 0) {
      for (String fileName : fileNames) {
        String path = address + "/" + bucketName + "/" + fileName;
        Photo photo = new Photo(path, albumId, "");
        photos.add(photo);
      }
    } else {
      return new ResponseResult<>(ResponseResultCode.Error, "操作失败");
    }

    int i = photoService.addPhoto(photos);
    if (i > 0) {
      result = new ResponseResult<>(ResponseResultCode.Success, "操作成功", "成功添加" + i + "条数据");
    } else {
      result = new ResponseResult<>(ResponseResultCode.Error, "操作失败");
    }
  }

  /**
   * 获取照片列表
   *
   * @param pageIndex
   * @param pageSize
   * @param albumId
   * @return
   */
  @GetMapping("/photo/list")
  public Page<Photo> getPhotoList(
      @RequestParam("pageIndex") int pageIndex,
      @RequestParam("pageSize") int pageSize,
      @RequestParam("albumId") int albumId) {

    return photoService.getPhotoList(pageIndex, pageSize, albumId);
  }

  /**
   * @param id
   */
  @Log(value = "删除照片", module = "相册管理")
  @DeleteMapping("/photo/delete")
  public void deletePhoto(@RequestParam("id") Integer id) {
    photoService.deletePhoto(id);
  }
}
