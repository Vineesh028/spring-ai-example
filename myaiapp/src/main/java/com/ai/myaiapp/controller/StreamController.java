package com.ai.myaiapp.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api")
public class StreamController {

    private final ChatClient chatClient;

    public StreamController(ChatClient chatClient){
        this.chatClient = chatClient;
    }


    @Value("classpath:/prompttemplates/userprompttemplate.st")
    Resource userPromptTemplate;

    @Value("classpath:/prompttemplates/systemprompt.st")
    Resource systemPromptTemplate;

    @GetMapping("/stream")
    public Flux<String> stream(@RequestParam("userName") String userName, @RequestParam("userMessage") String userMessage){

        return this.chatClient.prompt()
                .system(systemPromptTemplate)
                .user(promptUserSpec ->
                        promptUserSpec.text(userPromptTemplate)
                                .param("userName", userName)
                                .param("userMessage", userMessage))
                .stream().content();

    }
}
