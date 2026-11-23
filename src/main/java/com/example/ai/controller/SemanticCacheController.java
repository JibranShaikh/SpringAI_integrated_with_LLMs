package com.example.ai.controller;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class SemanticCacheController {


    private ChatClient chatClient;

    SemanticCacheController(@Qualifier("SemanticCacheChatClient") ChatClient chatClient){
        this.chatClient=chatClient;
    }

    @GetMapping("/semantic-cache/chat")
    public String semanticCacheChat(@RequestParam("message") String message){
        return chatClient
                .prompt()
                .user(message)
                .call()
                .content();

    }


}
