package com.atguigu.tingshu.album.service;

import com.atguigu.tingshu.model.album.AlbumInfo;
import com.atguigu.tingshu.query.album.AlbumInfoQuery;
import com.atguigu.tingshu.vo.album.AlbumInfoVo;
import com.atguigu.tingshu.vo.album.AlbumListVo;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface AlbumInfoService extends IService<AlbumInfo> {


    /**
     * 新增专辑
     * @param albumInfoVo
     * @return
     */
    void saveAlbumInfo(AlbumInfoVo albumInfoVo,Long userId);

    /**
     * 新增专辑统计信息
     * @param id
     * @param albumStatPlay
     */
    void saveAlbumStat(Long id, String albumStatPlay);

    /**
     * 分页查询用户专辑列表
     * @param page 当前页码
     * @param limit  页数
     * @param albumInfoQuery
     * @return 分页对象
     */
    Page<AlbumListVo> getUserAlbumPage(int page, int limit, AlbumInfoQuery albumInfoQuery);

    /**
     * 根据专辑id删除专辑
     * @param albumId 专辑id
     * @return
     */
    void removeAlbumInfo(Long albumId);

    /**
     * 根据专辑id回显专辑信息
     * @param albumId
     * @return
     */
    AlbumInfo getAlbumInfo(Long albumId);

    /**
     * 修改专辑
     * @param albumId
     * @param albumInfoVo
     * @return
     */
    void updateAlbumInfo(Long albumId, AlbumInfoVo albumInfoVo);
}
