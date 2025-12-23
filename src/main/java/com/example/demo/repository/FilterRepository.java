package com.example.demo.repository;

import com.example.demo.dto.TransactionDTO;
import com.example.demo.entity.TransactionEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class FilterRepository {
    @Autowired
    private EntityManager entityManager;

    public Page<TransactionEntity> filter(TransactionDTO filter, int page, int size) {

        StringBuilder selectQueryBuilder = new StringBuilder("SELECT s FROM TransactionEntity s ");
        StringBuilder countQueryBuilder = new StringBuilder("SELECT count(s) FROM TransactionEntity s ");

        StringBuilder builder = new StringBuilder(" where s.visible = true ");

        Map<String, Object> params = new HashMap<>();

        if (filter.getTransactionId() != null) { // condition by id
            builder.append(" and s.transactionId =:transactionId ");
            params.put("transactionId", filter.getTransactionId());
        }
        if (filter.getExternalId() != null) { // condition by name
            builder.append(" and s.externalId=:getExternalId ");
            params.put("getExternalId", filter.getExternalId());
        }
        if (filter.getCardId() != null) { // condition by surname with like
            builder.append(" and s.cardId :cardId ");
            params.put("cardId", filter.getCardId());
        }
        if (filter.getAfterBalance() != null) {
            builder.append(" and s.afterBalance =:afterBalance ");
            params.put("afterBalance", filter.getAfterBalance());
        }

        if (filter.getAmount() != null) {
            builder.append(" and s.amount :amount ");
            params.put("amount", filter.getAmount());

        }
        if (filter.getCurrency() != null) {
            builder.append(" and s.currency :currency ");
            params.put("currency", filter.getCurrency());

        }
        if (filter.getPurpose() != null) {
            builder.append(" and s.purpose :purpose ");
            params.put("purpose", filter.getPurpose());

        }
        if (filter.getExchangeRate() != null) {
            builder.append(" and s.exchangeRate :exchangeRate ");
            params.put("exchangeRate", filter.getExchangeRate());

        }

        selectQueryBuilder.append(builder);
        countQueryBuilder.append(builder);

        // select query
        Query selectQuery = entityManager.createQuery(selectQueryBuilder.toString());
        selectQuery.setFirstResult((page) * size); // 50
        selectQuery.setMaxResults(size); // 30
        params.forEach(selectQuery::setParameter);

        List<TransactionEntity> profileEntityList = selectQuery.getResultList();

        // totalCount query
        Query countQuery = entityManager.createQuery(countQueryBuilder.toString());
        params.forEach(countQuery::setParameter);

        Long totalElements = (Long) countQuery.getSingleResult();
        return new PageImpl<>(profileEntityList, PageRequest.of(page, size), totalElements);
    }
}

