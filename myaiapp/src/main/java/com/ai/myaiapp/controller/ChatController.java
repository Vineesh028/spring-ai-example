package com.ai.myaiapp.controller;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ChatController {

    private final ChatClient chatClient;

    public ChatController(ChatClient chatClient){
        this.chatClient = chatClient;
    }


    @Value("classpath:/prompttemplates/userprompttemplate.st")
    Resource userPromptTemplate;

    @Value("classpath:/prompttemplates/systemprompt.st")
    Resource systemPromptTemplate;

    @GetMapping("/chat")
    public String chat(@RequestParam("userName") String userName, @RequestParam("userMessage") String userMessage){

        return this.chatClient.prompt()
                .system(systemPromptTemplate)
                .user(promptUserSpec ->
                        promptUserSpec.text(userPromptTemplate)
                                .param("userName", userName)
                                .param("userMessage", userMessage))
                       .call().content();

    }
}
