package com.example.demo.controller;

import com.example.demo.mcp.EmployeeTools;
import org.springframework.ai.chat.ChatClient;
import org.springframework.ai.model.chat.ChatModel;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/ask")
public class AskController {

    private final ChatModel chatModel;
    private final EmployeeTools employeeTools;

    public AskController(ChatModel chatModel, EmployeeTools employeeTools) {
        this.chatModel = chatModel;
        this.employeeTools = employeeTools;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.TEXT_PLAIN_VALUE)
    public String ask(@RequestBody Map<String, String> body) {
        String question = body.getOrDefault("question", "");
        // Create a ChatClient, include available tools for this request
        String response = ChatClient.create(chatModel)
                .prompt(question)
                .tools(employeeTools)
                .call()
                .content();

        return response;
    }

}
