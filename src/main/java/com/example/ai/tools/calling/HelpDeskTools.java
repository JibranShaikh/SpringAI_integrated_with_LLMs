package com.example.ai.tools.calling;


import com.example.ai.advisors.TokenUsageAdvisor;
import com.example.ai.entity.HelpDeskTicket;
import com.example.ai.model.TicketRecord;
import com.example.ai.service.HelpDeskTicketService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class HelpDeskTools {

    private static final Logger logger = LoggerFactory.getLogger(HelpDeskTools.class);

    private final HelpDeskTicketService helpDeskTicketService;


    /// So this ToolContext is available inside the Spring AI framework.
    /// It's basically like an in memory object
    /// The object of the ToolContext is not going to be populated by the LLM model.
    /// It is the framework which is going to populate the information into this ToolContext.
    /// So the username which is used to fetch the data from db is being saved in the tool context.
    @Tool(name = "createTicket", description = "create support ticket", returnDirect = true)
    public String createTicket(@ToolParam(description = "Details to create support ticket")
                        TicketRecord ticketRecord, ToolContext toolContext){
            String username = (String) toolContext.getContext().get("username");
            logger.info("Creating support ticket for user: {} with details: {}", username, ticketRecord);
            HelpDeskTicket ticket = helpDeskTicketService.createTicket(ticketRecord,username);
            logger.info("Ticket created successfully with details: TicketId: {}, Username: {}", ticket.getId(), username);
            return "Ticket #" +ticket.getId() + "created successfully for user" + ticket.getUsername();
    }

    @Tool(name = "getTicketStatus", description = "fetch the status of the open tickets based on the username")
    public List<HelpDeskTicket> getTicketStatus(ToolContext toolContext) {
        String username = (String) toolContext.getContext().get("username");
        logger.info("Fetching open tickets for user: {}", username);
        List<HelpDeskTicket> tickets = helpDeskTicketService.getTicketByUsername(username);
        logger.info("Found {} tickets for user: {}", tickets.size(), username);
        //throw new RuntimeException("Unable to fetch ticket");
        return tickets;
    }

}
