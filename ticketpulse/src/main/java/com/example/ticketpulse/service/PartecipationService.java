package com.example.ticketpulse.service;

import com.example.ticketpulse.exception.ResourceNotFoundException;
import com.example.ticketpulse.model.dto.PartecipationRequest;
import com.example.ticketpulse.model.dto.PartecipationResponse;
import com.example.ticketpulse.model.entity.Event;
import com.example.ticketpulse.model.entity.Partecipation;
import com.example.ticketpulse.model.entity.PartecipationID;
import com.example.ticketpulse.model.entity.Singer;
import com.example.ticketpulse.repository.EventRepo;
import com.example.ticketpulse.repository.PartecipationRepo;
import com.example.ticketpulse.repository.SingerRepo;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
public class PartecipationService {

    private static final Logger log = LoggerFactory.getLogger(PartecipationService.class);

    private PartecipationRepo partecipationRepo;
    private EventRepo eventRepo;
    private SingerRepo singerRepo;

    @Transactional
    public PartecipationResponse createPartecipation(PartecipationRequest request,Long idm){
        log.info("Richiesta di partecipazione al cantante {} all'evento {}, da parte del manager",request.getIds(),request.getIde(),idm);

        Event event = eventRepo.findById(request.getIde())
                .orElseThrow(() -> new ResourceNotFoundException("Evento non trovato: " +request.getIde()));

        if(!event.getManager().getId().equals(idm)){
            log.warn("L'utente {} non è il manager dell'evento {}",idm,event.getId());
            throw new IllegalStateException("Non sei autorizzato ad effettuare questo comando su questo evento");
        }

        Singer singer = singerRepo.findById(request.getIds())
                .orElseThrow(() -> new ResourceNotFoundException("Cantante non trovato: " + request.getIds()));

        PartecipationID id = new PartecipationID(event.getId(), singer.getId());
        if(partecipationRepo.existsById(id))
            throw new IllegalStateException("Il cantante "+singer.getId()+" gia partecipa all' evento "+event.getId());

        List<Partecipation> sameDay = partecipationRepo.findBySingerAndDate(singer.getId(), event.getDate());
        if(!sameDay.isEmpty())
            throw new IllegalStateException("Il cantante "+singer.getId()+" gia partecipa a un' evento il giorno "+event.getDate());

        Partecipation partecipation = new Partecipation(event,singer);
        partecipationRepo.save(partecipation);

        log.info("La partecipazione del cantante {} all'evento {} è andata a buon fine",singer.getId(),event.getId());

        return PartecipationResponse.fromEntity(partecipation);
    }

    @Transactional(readOnly = true)
    public List<PartecipationResponse> findByEvent(Long ide){
        return partecipationRepo.findByIdIde(ide)
                .stream()
                .map(PartecipationResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PartecipationResponse> findBySinger(Long ids){
        return partecipationRepo.findByIdIds(ids)
                .stream()
                .map(PartecipationResponse::fromEntity)
                .toList();
    }

    @Transactional
    public void deletePartecipation(Long ide, Long ids,Long idm){
        log.info("Il manager {} sta provando ad eliminare la partecipazione del cantante {} all'evento {}",idm,ids,ide);

        PartecipationID id = new PartecipationID(ide,ids);

        if(!partecipationRepo.existsById(id))
            throw new ResourceNotFoundException("Partecipazione per l'evento "+ide+ " del cantante "+ids+" non trovata");

        Event event = eventRepo.findById(ide)
                .orElseThrow(() -> new ResourceNotFoundException("Evento non trovato: "+ide));
        if(!event.getManager().getId().equals(idm)){
            log.warn("Il manager {} ha provato a eliminare una partecipazione del'evento {}, non gestito da lui",idm,ide);
            throw new IllegalStateException("Non sei autorizzato ad effettuare questo comando su questo evento");
        }

        partecipationRepo.deleteById(id);

        log.info("La partecipazione del cantante {} all'evento {} è stata eliminata dal manager {}",ids,ide,idm);
    }

}
