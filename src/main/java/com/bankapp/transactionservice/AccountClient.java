package com.bankapp.transactionservice;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "ACCOUNTSERVICE")
public interface AccountClient {

    @PutMapping("/accounts/{id}/withdraw")
    String withdraw(@PathVariable("id") Long id, @RequestParam("amount") Double amount);

    @PutMapping("/accounts/{id}/deposit")
    String deposit(@PathVariable("id") Long id, @RequestParam("amount") Double amount);

}
