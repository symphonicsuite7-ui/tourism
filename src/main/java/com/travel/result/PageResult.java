package com.travel.result;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 分页结果包装类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> {
    /** 数据列表 */
    private List<T> records;
    
    /** 总记录数 */
    private Long total;
    
    /** 总页数 */
    private Long pages;
    
    /** 当前页码 */
    private Long pageNum;
    
    /** 每页记录数 */
    private Long pageSize;
    
    /** 是否有上一页 */
    public boolean hasPrevious() {
        return pageNum > 1;
    }
    
    /** 是否有下一页 */
    public boolean hasNext() {
        return pageNum < pages;
    }
} 