package com.atguigu.tingshu.album.service;

import com.alibaba.fastjson.JSONObject;
import com.atguigu.tingshu.model.album.BaseAttribute;
import com.atguigu.tingshu.model.album.BaseCategory1;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface BaseCategoryService extends IService<BaseCategory1> {


    /**
     * 查询所有分类
     * @return
     */
    List<JSONObject> getBaseCategoryList();

    /**
     * 根据一级分类id获取分类标签列表
     * @param category1Id 一级分类id
     * @return
     */
    List<BaseAttribute> getAttributeByCategoryId(Long category1Id);
}
