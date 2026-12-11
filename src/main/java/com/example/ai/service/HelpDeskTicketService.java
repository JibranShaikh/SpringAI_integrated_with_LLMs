package com.example.ai.service;

import com.example.ai.entity.HelpDeskTicket;
import com.example.ai.model.TicketRecord;
import com.example.ai.repository.HelpDeskTicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class HelpDeskTicketService {

    private final HelpDeskTicketRepository helpDeskTicketRepository;

    public HelpDeskTicketService(HelpDeskTicketRepository helpDeskTicketRepository) {
        this.helpDeskTicketRepository = helpDeskTicketRepository;
    }


    public HelpDeskTicket createTicket(TicketRecord ticketRecord, String username){
        HelpDeskTicket ticket = HelpDeskTicket.builder()
                .issue(ticketRecord.issue())
                .username(username)
                .status("OPEN")
                .createdAt(LocalDateTime.now())
                .eta(LocalDateTime.now().plusDays(7))
                .build();
        return helpDeskTicketRepository.save(ticket);
    }

    public List<HelpDeskTicket> getTicketByUsername(String username){
        return helpDeskTicketRepository.findByUsername(username);
    }
}
