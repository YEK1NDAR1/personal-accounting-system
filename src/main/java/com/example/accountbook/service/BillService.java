package com.example.accountbook.service;

import com.example.accountbook.dto.BillQueryRequest;
import com.example.accountbook.dto.BillRequest;
import com.example.accountbook.vo.BillVO;
import com.example.accountbook.vo.PageVO;
import java.util.List;

public interface BillService {

    BillVO create(Long userId, BillRequest request);

    PageVO<BillVO> page(Long userId, BillQueryRequest request);

    BillVO getDetail(Long userId, Long id);

    BillVO update(Long userId, Long id, BillRequest request);

    void delete(Long userId, Long id);

    void batchDelete(Long userId, List<Long> ids);
}
