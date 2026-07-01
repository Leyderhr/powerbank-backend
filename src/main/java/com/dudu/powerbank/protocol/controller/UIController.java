package com.dudu.powerbank.protocol.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

@Controller
@Slf4j
@RequestMapping("/ui")
public class UIController {
    @RequestMapping(value = {"", "/", "index.html"}, method = RequestMethod.GET)
    public String indexHtml(Model model){
        model.addAttribute("data", "111");
        return "/index";
    }

}
