/*
 *
 *      Copyright (c) 2018-2025, lengleng All rights reserved.
 *
 *  Redistribution and use in source and binary forms, with or without
 *  modification, are permitted provided that the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice,
 *  this list of conditions and the following disclaimer.
 *  Redistributions in binary form must reproduce the above copyright
 *  notice, this list of conditions and the following disclaimer in the
 *  documentation and/or other materials provided with the distribution.
 *  Neither the name of the pig4cloud.com developer nor the names of its
 *  contributors may be used to endorse or promote products derived from
 *  this software without specific prior written permission.
 *  Author: lengleng (wangiegie@gmail.com)
 *
 */

package com.dudu.powerbank.protocol.common;

//import io.swagger.annotations.ApiModel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.Accessors;


import java.io.Serializable;

/**
 * 响应信息主体
 *
 * @param <T>
 * @author lengleng
 */
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
//@ApiModel(value = "响应信息主体")
public class R<T> implements Serializable {

	private static final long serialVersionUID = 1L;

	@Getter
	@Setter
	@Schema(description = "状态码,200:成功,其他:失败", example = "200")
	private int code;

	@Getter
	@Setter
	@Schema(description = "错误码,0:成功,其他:失败", example = "0")
	private int type;

	@Getter
	@Setter
	@Schema(description = "错误描述", example = "OK")
	private String msg;

	@Getter
	@Setter
	@Schema(description = "自定义对象")
	private T data;

	@Getter
	@Schema(description = "时间戳(毫秒)", example = "1734015392498")
	private Long time = System.currentTimeMillis();

	public static <T> R<T> ok() {
		return restResult(null, 200, 0,"OK");
	}

	public static <T> R<T> ok(T data) {
		return restResult(data, 200, 0, "OK");
	}

	static <T> R<T> restResult(T data, int code, int type, String msg) {
		R<T> apiResult = new R<>();
		apiResult.setCode(code);
		apiResult.setType(type);
		apiResult.setData(data);
		apiResult.setMsg(msg);
		return apiResult;
	}

}
