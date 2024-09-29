package com.atguigu.tingshu.album.api;

import com.atguigu.tingshu.album.service.AlbumInfoService;
import com.atguigu.tingshu.common.result.Result;
import com.atguigu.tingshu.common.util.AuthContextHolder;
import com.atguigu.tingshu.model.album.AlbumInfo;
import com.atguigu.tingshu.query.album.AlbumInfoQuery;
import com.atguigu.tingshu.vo.album.AlbumInfoVo;
import com.atguigu.tingshu.vo.album.AlbumListVo;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "专辑管理")
@RestController
@RequestMapping("api/album/albumInfo")
@SuppressWarnings({"all"})
public class AlbumInfoApiController {

	@Autowired
	private AlbumInfoService albumInfoService;


	/**
	 * 新增专辑
	 * @param albumInfoVo
	 * @return
	 */
	@Operation(summary = "新增专辑")
	@PostMapping("/saveAlbumInfo")
	public Result saveAlbumInfo(@RequestBody @Validated AlbumInfoVo albumInfoVo){
		Long userId = AuthContextHolder.getUserId();
		albumInfoService.saveAlbumInfo(albumInfoVo,userId);
		return Result.ok();
	}

	/**
	 * 分页查询用户专辑列表
	 * @param page 当前页码
	 * @param limit  页数
	 * @param albumInfoQuery
	 * @return 分页对象
	 */
	@Operation(summary = "分页查询用户专辑列表")
	@PostMapping("/findUserAlbumPage/{page}/{limit}")
	public Result<Page<AlbumListVo>> getUserAlbumPage(
			@PathVariable int page ,
			@PathVariable int limit ,
			@RequestBody AlbumInfoQuery albumInfoQuery){

		Long userId = AuthContextHolder.getUserId();
		albumInfoQuery.setUserId(userId);
		Page<AlbumListVo> pageInfo = albumInfoService.getUserAlbumPage(page,limit,albumInfoQuery);
		return Result.ok(pageInfo);
	}

	/**
	 * 根据专辑id删除专辑
	 * @param albumId 专辑id
	 * @return
	 */
	@Operation(summary = "根据专辑id删除专辑")
	@DeleteMapping("/removeAlbumInfo/{id}")
	public Result removeAlbumInfo(@PathVariable("id") Long id){
		albumInfoService.removeAlbumInfo(id);
		return Result.ok();
	}


	/**
	 * 修改专辑
	 * @param albumId
	 * @param albumInfoVo
	 * @return
	 */
	@Operation(summary = "修改专辑")
	@PutMapping("/updateAlbumInfo/{id}")
	public Result updateAlbumInfo(@PathVariable("id") Long albumId,@RequestBody AlbumInfoVo albumInfoVo){
		albumInfoService.updateAlbumInfo(albumId,albumInfoVo);
		return Result.ok();
	}


	/**
	 * 根据专辑id回显专辑信息及其属性列表
	 * @param albumId
	 * @return
	 */
	@Operation(summary = "根据专辑ID查询专辑信息包含专辑属性列表")
	@GetMapping("/getAlbumInfo/{id}")
	public Result<AlbumInfo> getAlbumInfo(@PathVariable("id") Long albumId){
		AlbumInfo albumInfo = albumInfoService.getAlbumInfo(albumId);
		return Result.ok(albumInfo);
	}

}

