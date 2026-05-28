package com.example.accountbook.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.accountbook.dto.BillQueryRequest;
import com.example.accountbook.dto.BillRequest;
import com.example.accountbook.entity.Bill;

public interface BillService {

    Bill create(Long userId, BillRequest request);

    Page<Bill> page(Long userId, BillQueryRequest request);

    Bill getDetail(Long userId, Long id);

    Bill update(Long userId, Long id, BillRequest request);

    void delete(Long userId, Long id);
}
