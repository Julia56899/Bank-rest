package com.example.bankrest.transfer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transfers")
public class TransferController {

    @Autowired
    private TransferService transferService;

    // перевод между своими картами
    @PostMapping
    public String transfer(@RequestBody TransferRequest request) {
        // передаём запрос в сервис и возвращаем результат
        return transferService.transfer(request);
    }
}
