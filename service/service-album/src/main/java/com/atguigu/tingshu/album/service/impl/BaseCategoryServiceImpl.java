package com.atguigu.tingshu.album.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.atguigu.tingshu.album.mapper.*;
import com.atguigu.tingshu.album.service.BaseCategoryService;
import com.atguigu.tingshu.model.album.BaseAttribute;
import com.atguigu.tingshu.model.album.BaseAttributeValue;
import com.atguigu.tingshu.model.album.BaseCategory1;
import com.atguigu.tingshu.model.album.BaseCategoryView;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@SuppressWarnings({"all"})
public class BaseCategoryServiceImpl extends ServiceImpl<BaseCategory1Mapper, BaseCategory1> implements BaseCategoryService {

	@Autowired
	private BaseCategory1Mapper baseCategory1Mapper;

	@Autowired
	private BaseCategory2Mapper baseCategory2Mapper;

	@Autowired
	private BaseCategory3Mapper baseCategory3Mapper;

	@Autowired
	private BaseCategoryViewMapper baseCategoryViewMapper;

	@Autowired
	private BaseAttributeMapper baseAttributeMapper;

	@Autowired
	private BaseAttributeValueMapper baseAttributeValueMapper;


	/**
	 * 查询所有分类
	 * @return
	 */
	@Override
	public List<JSONObject> getBaseCategoryList() {
		// 1.查询视图所有数据
		List<BaseCategoryView> baseCategoryViews = baseCategoryViewMapper.selectList(null);
		if (CollectionUtil.isEmpty(baseCategoryViews)){
			return Collections.emptyList();
		}
		// 2.根据一级分类id进行分组
		Map<Long, List<BaseCategoryView>> category1Map = baseCategoryViews.stream().collect(Collectors.groupingBy(BaseCategoryView::getCategory1Id));
		List list = new ArrayList<>();
		for (Map.Entry<Long, List<BaseCategoryView>> category1Entry : category1Map.entrySet()) {
			List<BaseCategoryView> category1EntryValue = category1Entry.getValue();
			BaseCategoryView baseCategoryView1 = category1EntryValue.get(0);
			// 2.1 获取一级分类id和名称
			Long category1Id = baseCategoryView1.getCategory1Id();
			String category1Name = baseCategoryView1.getCategory1Name();
			// 2.2 封装一级分类的id和名称
			JSONObject jsonObject1 = new JSONObject();
			jsonObject1.put("categoryId",category1Id);
			jsonObject1.put("categoryName", category1Name);
			// 2.3 用集合接收一级分类下 二级分类的数据
			List category2List = new ArrayList();
			// 3.再根据二级分类id进行分组
			Map<Long, List<BaseCategoryView>> category2Map = category1EntryValue.stream().collect(Collectors.groupingBy(BaseCategoryView::getCategory2Id));
			for (Map.Entry<Long, List<BaseCategoryView>> category2Entry : category2Map.entrySet()) {
				List<BaseCategoryView> category2EntryValue = category2Entry.getValue();
				BaseCategoryView baseCategoryView2 = category2EntryValue.get(0);
				// 3.1 获取二级分类id和名称
				Long category2Id = baseCategoryView2.getCategory2Id();
				String category2Name = baseCategoryView2.getCategory2Name();
				// 3.2 封装二级分类id和名称
				JSONObject jsonObject2 = new JSONObject();
				jsonObject2.put("categoryId", category2Id);
				jsonObject2.put("categoryName", category2Name);
				// 3.3 用集合接收该二级分类下的 三级分类的数据
				List category3List = new ArrayList();
				// 4. 遍历三级分类的数据
				for (BaseCategoryView baseCategoryView3 : category2EntryValue) {
					// 4.1 获取三级分类的id和名称
					Long category3Id = baseCategoryView3.getCategory3Id();
					String category3Name = baseCategoryView3.getCategory3Name();
					// 4.2 封装三级分类的id和名称
					JSONObject jsonObject3 = new JSONObject();
					jsonObject3.put("categoryId", category3Id);
					jsonObject3.put("categoryName", category3Name);
					// 3.4 把三级分类的数据收集到集合中
					category3List.add(jsonObject3);
				}
				// 3.5 把三级分类的数据封装到二级分类的子分类下
				jsonObject2.put("categoryChild", category3List);
				// 2.4 把二级分类数据收集到集合中
				category2List.add(jsonObject2);
			}
			// 2.5 把二级分类数据封装到一级分类的子分类下
			jsonObject1.put("categoryChild", category2List);
			// 5. 最后把封装好的数据添加到集合中返回
			list.add(jsonObject1);
		}
		return list;
	}

	/**
	 * 根据一级分类id获取分类标签列表
	 * @param category1Id 一级分类id
	 * @return
	 */
	@Override
	public List<BaseAttribute> getAttributeByCategoryId(Long category1Id) {
		/*// 方法一: 分别查询两个表
		LambdaQueryWrapper<BaseAttribute> lambdaQueryWrapper = new LambdaQueryWrapper<>();
		lambdaQueryWrapper.eq(BaseAttribute::getCategory1Id,category1Id );
		List<BaseAttribute> baseAttributes = baseAttributeMapper.selectList(lambdaQueryWrapper);
		for (BaseAttribute baseAttribute : baseAttributes) {
			List<BaseAttributeValue> baseAttributeValues = baseAttributeValueMapper.selectList(new LambdaQueryWrapper<BaseAttributeValue>().eq(BaseAttributeValue::getAttributeId, baseAttribute.getId()));
			baseAttribute.setAttributeValueList(baseAttributeValues);
		}*/

		return baseAttributeMapper.getAttributeByCategoryId(category1Id);
	}
}
