package com.smartmember.common.core.page;

import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;

/**
 * 分页查询参数
 */
@Data
public class PageQuery {

    @Min(value = 1, message = "页码最小为1")
    private int page = 1;

    @Min(value = 1, message = "每页条数最小为1")
    @Max(value = 100, message = "每页条数最大为100")
    private int size = 20;

    private String sortField;

    private String sortOrder;

    public int getOffset() {
        return (page - 1) * size;
    }
}
