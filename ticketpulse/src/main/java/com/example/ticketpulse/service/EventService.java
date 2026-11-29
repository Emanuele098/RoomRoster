package com.example.ticketpulse.service;


import com.example.ticketpulse.exception.ResourceNotFoundException;
import com.example.ticketpulse.model.dto.EventRequest;
import com.example.ticketpulse.model.dto.EventResponse;
import com.example.ticketpulse.model.dto.EventUpdate;
import com.example.ticketpulse.model.dto.SingerInfo;
import com.example.ticketpulse.model.entity.Event;
import com.example.ticketpulse.model.entity.Place;
import com.example.ticketpulse.model.entity.Role;
import com.example.ticketpulse.model.entity.Users;
import com.example.ticketpulse.repository.EventRepo;
import com.example.ticketpulse.repository.PartecipationRepo;
import com.example.ticketpulse.repository.PlaceRepo;
import com.example.ticketpulse.repository.UsersRepo;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.util.List;

@Service
@AllArgsConstructor
public class EventService {

    private static final Logger log = LoggerFactory.getLogger(EventService.class);

    private EventRepo eventRepo;
    private PlaceRepo placeRepo;
    private UsersRepo usersRepo;
    private PartecipationRepo partecipationRepo;

    private EmailService emailService;

    @Transactional
    public EventResponse createEvent(EventRequest request,Long idm){
        log.info("Richiesta creazione evento '{}' da parte dell'utente {}", request.getName(), idm);

        Place place = placeRepo.findById(request.getIdp())
                .orElseThrow(() -> new ResourceNotFoundException("Place non trovato: " + request.getIdp()));

        Users manager = usersRepo.findById(idm)
                .orElseThrow(() -> new ResourceNotFoundException("Utente non trovato: " + idm));

        if (manager.getPermit() != Role.manager) {
            log.warn("Tentativo di creazione evento da utente non manager: {}", idm);
            throw new IllegalStateException("Solo un utente con ruolo MANAGER puo' creare eventi");
        }

        Event event = request.toEntity(place, manager);

        eventRepo.save(event);

        log.info("Evento creato con id {}", event.getId());

        return EventResponse.fromEntity(event);
    }

    @Transactional(readOnly = true)
    public EventResponse findById(Long id){
        Event event = eventRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Evento non trovato: " +id ));

        List<SingerInfo> singers = partecipationRepo.findByIdIde(id)
                .stream()
                .map(p -> new SingerInfo(p.getSinger().getId(), p.getSinger().getName(),
                        p.getSinger().getDescription(),p.getSinger().getUrlImage()))
                .toList();

        return EventResponse.fromEntity(event,singers);
    }

    @Transactional(readOnly = true)
    public List<EventResponse> findAll(){
        return eventRepo.findAll()
                .stream()
                .map(event -> {
                    List<SingerInfo> singers = partecipationRepo.findByIdIde(event.getId())
                            .stream()
                            .map(p -> new SingerInfo(p.getSinger().getId(), p.getSinger().getName(),
                                    p.getSinger().getDescription(),p.getSinger().getUrlImage()))
                            .toList();
                    return EventResponse.fromEntity(event, singers);
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EventResponse> findByName(String name){
        return eventRepo.findByNameContainingIgnoreCase(name)
                .stream()
                .map(EventResponse:: fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EventResponse> findByPlace(Long idp){
        return eventRepo.findByPlaceId(idp)
                .stream()
                .map(EventResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EventResponse> findByManager(Long idm){
        return eventRepo.findByManagerId(idm)
                .stream()
                .map(EventResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EventResponse> findBySingerName(String name){
        return eventRepo.findBySingerName(name)
                .stream()
                .map(event -> {
                    List<SingerInfo> singers = partecipationRepo.findByIdIde(event.getId())
                            .stream()
                            .map(p -> new SingerInfo(p.getSinger().getId(), p.getSinger().getName(),
                                    p.getSinger().getDescription(),p.getSinger().getUrlImage()))
                            .toList();
                    return EventResponse.fromEntity(event, singers);
                })
                .toList();
    }

    @Transactional
    public EventResponse updateEvent(Long ide, EventUpdate request, Long idm) {

        Event event = eventRepo.findById(ide)
                .orElseThrow(() -> new ResourceNotFoundException("Evento non trovato: " + ide));

        if (!event.getManager().getId().equals(idm)) {
            throw new IllegalStateException("Non sei autorizzato a modificare questo evento");
        }


        event.setPrice(request.getPrice());
        event.setDate(request.getDate());
        event.setTime(request.getTime());

        eventRepo.save(event);

        return EventResponse.fromEntity(event);
    }

    @Transactional(readOnly = true)
    public void questionByUser(Long idu, Long ide,String question){

        log.info("L'utente {} vuole fare una domanda per l'evento {}",idu,ide);

        Users user = usersRepo.findById(idu)
                .orElseThrow(() -> new ResourceNotFoundException("Utente non trovato: "+idu));

        Event event = eventRepo.findById(ide)
                .orElseThrow(() -> new ResourceNotFoundException("Evento non trovato: "+ide));

        if(question.isEmpty()) throw new IllegalStateException("il campo della domanda non deve mancare");

        emailService.question(user.getEmail(), event.getManager().getEmail(), event.getName(), question);

        log.info("La domanda dell'utente {} per l'evento {} è stata inviata",idu,ide);

    }

    /*
    Scritta per completezza non so se implementarla
    @Transactional
    public void deleteEvent(Long ide, Long idm){
        log.info("Il manager con id {} sta tentando di eliminare l'evento con id {}",idm,ide);

        Event event = eventRepo.findById(ide)
                .orElseThrow(() -> new ResourceNotFoundException("Evento non trovato: " +ide));
        if(!event.getManager().getId().equals(idm){
            log.warn("Utente {} ha provato ad eliminare l' evento {} non gestito da lui",idm,ide);
            throw new IllegalStateException("Non sei autorizzato ad effettuare questo comando su questo evento");
        }
        eventRepo.delete(event);
        log.info("L'evento {} è stato eliminato da manager {}",ide,idm);
    }
    */


}
