package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.service.ClientService;
import com.epam.rd.autocode.spring.project.service.impl.ClientBlockService;
import com.epam.rd.autocode.spring.project.validation.OnCreate;
import jakarta.validation.Valid;
import jakarta.validation.groups.Default;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/api/v1/clients")
@PreAuthorize("hasAuthority('ROLE_EMPLOYEE')")
@RequiredArgsConstructor
public class ClientController {

   private final ClientService clientService;
   private final ClientBlockService clientBlockService;

    @GetMapping
    public String getAllClients(Model model) {
        model.addAttribute("clients", clientService.getAllClients());
        model.addAttribute("blockedEmails", clientBlockService.getBlockedEmails());
        return "clients/list";
    }

   @GetMapping("/{email}")
    public String getClientByEmail(@PathVariable String email, Model model){
       ClientDTO client  =  clientService.getClientByEmail(email);
       model.addAttribute("client", client);
       return "clients/details";
   }

   @GetMapping("/add")
   public String showAddClientForm(Model model){
       model.addAttribute("client", new ClientDTO());
       model.addAttribute("isNew", true);
       return "clients/form";
   }

   @PostMapping("/add")
   public String addClient(@Validated({Default.class, OnCreate.class}) @ModelAttribute("client") ClientDTO clientDTO,
                           BindingResult bindingResult,
                           Model model){
        if(bindingResult.hasErrors()){
            model.addAttribute("isNew", true);
            return "clients/form";
        }
        clientService.addClient(clientDTO);
        return "redirect:/api/v1/clients";
   }

   @GetMapping("/edit/{email}")
   public String showEditClientForm(@PathVariable String email, Model model){
       ClientDTO client = clientService.getClientByEmail(email);
       model.addAttribute("client", client);
       model.addAttribute("isNew", false);
       return "clients/form";
   }

   @PostMapping("/edit/{email}")
   public String updateClient(@PathVariable String email,
                              @Valid @ModelAttribute ("client") ClientDTO clientDTO,
                              BindingResult bindingResult,
                              Model model) {
       if(bindingResult.hasErrors()){
           model.addAttribute("isNew", false);
           return "clients/form";
       }
       clientService.updateClientByEmail(email, clientDTO);
       return "redirect:/api/v1/clients";
   }

   @PostMapping("/delete/{email}")
   public String deleteClient(@PathVariable String email) {
       clientService.deleteClientByEmail(email);
       return "redirect:/api/v1/clients";
   }

    @PostMapping("/block/{email}")
    public String blockClient(@PathVariable String email) {
        clientBlockService.blockClient(email);
        return "redirect:/api/v1/clients";
    }

    @PostMapping("/unblock/{email}")
    public String unblockClient(@PathVariable String email) {
        clientBlockService.unblockClient(email);
        return "redirect:/api/v1/clients";
    }
}
