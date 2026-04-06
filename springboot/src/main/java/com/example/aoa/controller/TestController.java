package com.example.aoa.controller;

import com.example.aoa.commom.Result;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test")
@AllArgsConstructor
@Slf4j
public class TestController {


    @GetMapping("/get")
    public Result<String> get() {
        log.info("get");
        return Result.success("test");
    }
}
