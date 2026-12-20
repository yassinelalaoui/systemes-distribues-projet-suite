package ma.glsid.credit.credit;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CreditServiceTest {
    final CreditRepository repo=mock(CreditRepository.class);
    final OutboxRepository events=mock(OutboxRepository.class);
    final CreditService service=new CreditService(repo,events,new ObjectMapper());
    @Test void createsPendingAndEvent() {
        when(repo.save(any())).thenAnswer(i->i.getArgument(0));
        var request=service.submit("client-sub",12000,24,"ANGULAR");
        assertEquals("PENDING",request.status);
        assertNotNull(request.reference);
        verify(events).save(argThat(e->e.reference.equals(request.reference) && e.payload.contains("CREATED")));
    }
    @Test void rejectsInvalidInputWithoutEvent() {
        assertThrows(ResponseStatusException.class,()->service.submit("client-sub",0,24,"TELEGRAM"));
        verifyNoInteractions(repo,events);
    }
    @Test void decisionIsFinalAndHasReason() {
        var r=new CreditRequest("client-sub",12000,24,"TELEGRAM");
        when(repo.findById(r.reference)).thenReturn(Optional.of(r));
        service.decide(r.reference,"ACCEPTED","Dossier complet");
        assertEquals("ACCEPTED",r.status);
        assertNotNull(r.decidedAt);
        assertThrows(ResponseStatusException.class,()->service.decide(r.reference,"REFUSED","Autre"));
        verify(events,times(1)).save(any());
    }
}
