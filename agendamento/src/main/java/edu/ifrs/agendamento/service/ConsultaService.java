package edu.ifrs.agendamento.service;

import java.time.*;
import java.util.*;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import edu.ifrs.agendamento.payload.*;
import edu.ifrs.agendamento.model.*;
import io.micrometer.core.instrument.MeterRegistry;
import io.quarkus.logging.Log;
import io.quarkus.narayana.jta.QuarkusTransaction;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.ClientErrorException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class ConsultaService {

    static final int UNPROCESSABLE = 422;

    @Inject
    CadastroService cadastro;
    
    @Inject
    MeterRegistry metricas;
   
    @ConfigProperty(name = "agendapet.consulta.duracao-minutos", defaultValue = "30")
    int duracaoMinutos;

    public Consulta agendar(ConsultaRequest req) {
        cadastro.validarPetETutor(req.petId(), req.tutorId());

        return QuarkusTransaction.requiringNew().call(() -> {
            LocalDateTime fim = req.inicio().plusMinutes(duracaoMinutos);
            Veterinario vet = travarVeterinario(req.veterinarioId());
            validarHorario(vet, req.inicio(), fim, null);

            Consulta c = new Consulta();
            c.petId = req.petId();
            c.tutorId = req.tutorId();
            c.veterinario = vet;
            c.inicio = req.inicio();
            c.fim = fim;
            c.motivo = req.motivo();
            c.persist();
            contar("agendada");
            Log.infof("Consulta %d agendada: vet=%d pet=%d inicio=%s", c.id, vet.id, c.petId, c.inicio);
            return c;
        });
    }

   
    public Consulta reagendar(Long id, LocalDateTime novoInicio) {
        Consulta atual = buscarAgendada(id);
        cadastro.validarPetETutor(atual.petId, atual.tutorId);

        return QuarkusTransaction.requiringNew().call(() -> {
            Consulta c = buscarAgendada(id);
            LocalDateTime fim = novoInicio.plusMinutes(duracaoMinutos);
            Veterinario vet = travarVeterinario(c.veterinario.id);
            validarHorario(vet, novoInicio, fim, c.id);
            contar("reagendada");
            Log.infof("Consulta %d reagendada: %s -> %s", c.id, c.inicio, novoInicio);
            c.inicio = novoInicio;
            c.fim = fim;
            return c;
        });
    }

    @Transactional
    public Consulta cancelar(Long id) {
        Consulta c = buscarAgendada(id);
        c.status = StatusConsulta.CANCELADA;
        contar("cancelada");
        Log.infof("Consulta %d cancelada", c.id);
        return c;
    }

    
    public List<HorarioPayload> horariosLivres(Long veterinarioId, LocalDate data) {
        if (Veterinario.findById(veterinarioId) == null) {
            throw new NotFoundException("Veterinário " + veterinarioId + " não encontrado");
        }
        List<Disponibilidade> disponibilidades = Disponibilidade.list(
                "veterinario.id = ?1 and diaSemana = ?2 order by horaInicio",
                veterinarioId, data.getDayOfWeek());
        List<Consulta> ocupadas = Consulta.list(
                "veterinario.id = ?1 and status = ?2 and inicio >= ?3 and inicio < ?4",
                veterinarioId, StatusConsulta.AGENDADA, data.atStartOfDay(), data.plusDays(1).atStartOfDay());

        LocalDateTime agora = LocalDateTime.now();
        List<HorarioPayload> livres = new ArrayList<>();
        for (Disponibilidade d : disponibilidades) {
            LocalDateTime inicio = data.atTime(d.horaInicio);
            LocalDateTime limite = data.atTime(d.horaFim);
            while (!inicio.plusMinutes(duracaoMinutos).isAfter(limite)) {
                LocalDateTime fim = inicio.plusMinutes(duracaoMinutos);
                LocalDateTime i = inicio; // variável "efetivamente final" para usar na lambda
                boolean ocupado = ocupadas.stream().anyMatch(c -> c.inicio.isBefore(fim) && c.fim.isAfter(i));
                if (!ocupado && inicio.isAfter(agora)) {
                    livres.add(new HorarioPayload(inicio, fim));
                }
                inicio = fim;
            }
        }
        return livres;
    }

    private void contar(String operacao) {
        metricas.counter("agendapet.consultas", "operacao", operacao).increment();
    }

    private Consulta buscarAgendada(Long id) {
        Consulta c = Consulta.<Consulta>findByIdOptional(id)
                .orElseThrow(() -> new NotFoundException("Consulta " + id + " não encontrada"));
        if (c.status != StatusConsulta.AGENDADA) {
            throw new ClientErrorException("Consulta " + id + " está " + c.status, Response.Status.CONFLICT);
        }
        return c;
    }
   
    Veterinario travarVeterinario(Long veterinarioId) {
        Veterinario vet = Veterinario.findById(veterinarioId, LockModeType.PESSIMISTIC_WRITE);
        if (vet == null) {
            throw new NotFoundException("Veterinário " + veterinarioId + " não encontrado");
        }
        if (!vet.ativo) {
            throw new ClientErrorException("Veterinário " + veterinarioId + " está inativo", UNPROCESSABLE);
        }
        return vet;
    }

    void validarHorario(Veterinario vet, LocalDateTime inicio, LocalDateTime fim, Long ignorarConsultaId) {
        boolean dentroDoExpediente = inicio.toLocalDate().equals(fim.toLocalDate())
                && Disponibilidade.count(
                        "veterinario.id = ?1 and diaSemana = ?2 and horaInicio <= ?3 and horaFim >= ?4",
                        vet.id, inicio.getDayOfWeek(), inicio.toLocalTime(), fim.toLocalTime()) > 0;
        if (!dentroDoExpediente) {
            throw new ClientErrorException("Horário fora da disponibilidade do veterinário " + vet.id,
                    UNPROCESSABLE);
        }

        
        long conflitos = Consulta.count(
                "veterinario.id = ?1 and status = ?2 and inicio < ?3 and fim > ?4 and id <> ?5",
                vet.id, StatusConsulta.AGENDADA, fim, inicio,
                ignorarConsultaId == null ? -1L : ignorarConsultaId);
        if (conflitos > 0) {
            throw new ClientErrorException("Veterinário " + vet.id + " já possui consulta nesse horário",
                    Response.Status.CONFLICT);
        }
    }
}
