package com.atguigu.tingshu.album.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.atguigu.tingshu.album.mapper.AlbumAttributeValueMapper;
import com.atguigu.tingshu.album.mapper.AlbumInfoMapper;
import com.atguigu.tingshu.album.mapper.AlbumStatMapper;
import com.atguigu.tingshu.album.mapper.TrackInfoMapper;
import com.atguigu.tingshu.album.service.AlbumInfoService;
import com.atguigu.tingshu.common.constant.SystemConstant;
import com.atguigu.tingshu.model.album.AlbumAttributeValue;
import com.atguigu.tingshu.model.album.AlbumInfo;
import com.atguigu.tingshu.model.album.AlbumStat;
import com.atguigu.tingshu.model.album.TrackInfo;
import com.atguigu.tingshu.query.album.AlbumInfoQuery;
import com.atguigu.tingshu.vo.album.AlbumAttributeValueVo;
import com.atguigu.tingshu.vo.album.AlbumInfoVo;
import com.atguigu.tingshu.vo.album.AlbumListVo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@SuppressWarnings({"all"})
public class AlbumInfoServiceImpl extends ServiceImpl<AlbumInfoMapper, AlbumInfo> implements AlbumInfoService {

	@Autowired
	private AlbumInfoMapper albumInfoMapper;
	@Autowired
	private AlbumAttributeValueMapper albumAttributeValueMapper;
	@Autowired
	private AlbumStatMapper albumStatMapper;
	@Autowired
	private TrackInfoMapper trackInfoMapper;

	/**
	 * 新增专辑
	 * @param albumInfoVo
	 * @return
	 */
	@Transactional(rollbackFor = Exception.class)
	@Override
	public void saveAlbumInfo(AlbumInfoVo albumInfoVo,Long userId) {
		AlbumInfo albumInfo = BeanUtil.copyProperties(albumInfoVo, AlbumInfo.class);
		// 1.设置用户id
		albumInfo.setUserId(userId);
		// 2. 判断专辑是否收费
		if(!albumInfo.getPayType().equals(SystemConstant.ALBUM_PAY_TYPE_FREE)){
			// 2.1 收费 ,设置试听集数和时间
			albumInfo.setTracksForFree(5);
		}
		// 3. 设置审核状态
		albumInfo.setStatus(SystemConstant.ALBUM_STATUS_PASS);
		// 4. 保存专辑 , 得到专辑id
		save(albumInfo);
		Long albumId = albumInfo.getId();
		// 5. 向专辑属性关系表中新增若干条数据
		List<AlbumAttributeValueVo> albumAttributeValueVoList = albumInfoVo.getAlbumAttributeValueVoList();
		if(CollectionUtil.isNotEmpty(albumAttributeValueVoList)){
			for (AlbumAttributeValueVo albumAttributeValueVo : albumAttributeValueVoList) {
				AlbumAttributeValue albumAttributeValue = BeanUtil.copyProperties(albumAttributeValueVo, AlbumAttributeValue.class);
				// 6. 关联专辑id
				albumAttributeValue.setAlbumId(albumId);
				// 6.1 新增专辑属性
				albumAttributeValueMapper.insert(albumAttributeValue);
			}
		}
		// 7.向专辑统计表中新增四条记录(播放数，订阅数，购买数，评论数)
		this.saveAlbumStat(albumId, SystemConstant.ALBUM_STAT_PLAY);
		this.saveAlbumStat(albumId, SystemConstant.ALBUM_STAT_SUBSCRIBE);
		this.saveAlbumStat(albumId, SystemConstant.ALBUM_STAT_BROWSE);
		this.saveAlbumStat(albumId, SystemConstant.ALBUM_STAT_COMMENT);

	}

	/**
	 * 初始化保存专辑统计信息
	 * @param albumId 专辑ID
	 * @param statType 统计类型
	 */
	@Override
	public void saveAlbumStat(Long albumId, String statType) {
		AlbumStat albumStat = new AlbumStat();
		albumStat.setAlbumId(albumId);
		albumStat.setStatType(statType);
		albumStat.setStatNum(0);
		albumStatMapper.insert(albumStat);
	}

	/**
	 * 分页查询用户专辑列表
	 * @param page 当前页码
	 * @param limit  页数
	 * @param albumInfoQuery
	 * @return 分页对象
	 */
	@Override
	public Page<AlbumListVo> getUserAlbumPage(int page, int limit, AlbumInfoQuery albumInfoQuery) {
		Page<AlbumListVo> pageInfo = new Page<>(page,limit);
		pageInfo = albumInfoMapper.getUserAlbumPage(pageInfo,albumInfoQuery);
		return pageInfo;
	}

	/**
	 * 根据专辑id删除专辑
	 * 1.逻辑删除专辑属性关系表
	 * 2.逻辑删除专辑统计表
	 * @param albumId 专辑id
	 * @return
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void removeAlbumInfo(Long albumId) {
		//1.根据专辑id删除专辑列表
		albumInfoMapper.deleteById(albumId);

		//2.根据专辑id删除专辑属性列表
		LambdaQueryWrapper<AlbumAttributeValue> albumAttributeValueLambdaQueryWrapper = new LambdaQueryWrapper<>();
		albumAttributeValueLambdaQueryWrapper.eq(AlbumAttributeValue::getAlbumId, albumId);
		albumAttributeValueMapper.delete(albumAttributeValueLambdaQueryWrapper);

		//3.根据专辑id删除专辑统计列表
		LambdaQueryWrapper<AlbumStat> albumStatLambdaQueryWrapper = new LambdaQueryWrapper<>();
		albumStatLambdaQueryWrapper.eq(AlbumStat::getAlbumId,albumId);
		albumStatMapper.delete(albumStatLambdaQueryWrapper);

		//4.根据专辑ID删除声音列表
		LambdaQueryWrapper<TrackInfo> trackInfoLambdaQueryWrapper = new LambdaQueryWrapper<>();
		trackInfoLambdaQueryWrapper.eq(TrackInfo::getAlbumId, albumId);
		trackInfoMapper.delete(trackInfoLambdaQueryWrapper);

	}

	/**
	 * 根据专辑id回显专辑信息
	 * @param albumId
	 * @return
	 */
	@Override
	public AlbumInfo getAlbumInfo(Long albumId) {
		// 1.根据专辑id查询专辑属性
		LambdaQueryWrapper<AlbumAttributeValue> albumAttributeValueLambdaQueryWrapper = new LambdaQueryWrapper<>();
		albumAttributeValueLambdaQueryWrapper.eq(AlbumAttributeValue::getAlbumId,albumId);
		List<AlbumAttributeValue> attributeValues = albumAttributeValueMapper.selectList(albumAttributeValueLambdaQueryWrapper);
		// 2.根据专辑id查询专辑
		AlbumInfo albumInfo = albumInfoMapper.selectById(albumId);
		// 3.设置专辑的属性
		albumInfo.setAlbumAttributeValueVoList(attributeValues);
		return albumInfo;
	}

	/**
	 * 修改专辑
	 * @param albumId
	 * @param albumInfoVo
	 * @return
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updateAlbumInfo(Long albumId, AlbumInfoVo albumInfoVo) {
		// 1. 将专辑vo对象转成po
		AlbumInfo albumInfo = BeanUtil.copyProperties(albumInfoVo, AlbumInfo.class);
		// 2. 设置专辑id
		albumInfo.setId(albumId);
		// 3. 更新专辑表信息
		albumInfoMapper.updateById(albumInfo);
		// 4. 把专辑属性关系表删除
		LambdaQueryWrapper<AlbumAttributeValue> lambdaQueryWrapper = new LambdaQueryWrapper<AlbumAttributeValue>()
				.eq(AlbumAttributeValue::getAlbumId, albumId);
		albumAttributeValueMapper.delete(lambdaQueryWrapper);

		// 5. 再把新的专辑关系表新增
		List<AlbumAttributeValueVo> albumAttributeValueVoList = albumInfoVo.getAlbumAttributeValueVoList();
		if (CollectionUtil.isEmpty(albumAttributeValueVoList)) {
			return;
		}
		for (AlbumAttributeValueVo albumAttributeValueVo : albumAttributeValueVoList) {
			AlbumAttributeValue albumAttributeValue = BeanUtil.copyProperties(albumAttributeValueVo, AlbumAttributeValue.class);
			albumAttributeValue.setAlbumId(albumId);
			albumAttributeValueMapper.insert(albumAttributeValue);
		}

	}
}
