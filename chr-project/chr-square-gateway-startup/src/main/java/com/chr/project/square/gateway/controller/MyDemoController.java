package com.chr.project.square.gateway.controller;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @description: some desc
 * @className MyDemoController
 * @author: wanghao
 * @email: wangh@chr-group.net
 * @date: 2022/1/13 18:24
 */
@RestController
public class MyDemoController {
    @RequestMapping("sayHello/{id}")
    public String sayHello(@PathVariable String id){
       return "hello "+id;
    }
}
