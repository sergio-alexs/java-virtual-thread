package com.vinsguru.externalservices.sec01.service;

import com.github.javafaker.Faker;
import java.util.HashSet;
import java.util.List;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

    private List<String> list;

    @Autowired
    private Faker faker;

    @PostConstruct
    private void init() {
        HashSet<String> set = new HashSet();

        while(set.size() <= 100) {
            set.add(this.faker.commerce().productName());
        }

        this.list = set.stream().toList();
    }

    public String getProduct(Integer id) {
        return id > 0 && id <= 51 ? (String)this.list.get(id - 1) : null;
    }
}
