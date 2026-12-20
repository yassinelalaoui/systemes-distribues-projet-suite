package ma.glsid.credit.notification;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;
class NotificationConsumerTest {
    @Test void replayDoesNotCreateDuplicate() throws Exception {
        var repo=mock(NotificationRepository.class);
        var consumer=new NotificationConsumer(repo,new ObjectMapper());
        String event="{\"eventId\":\"event-1\",\"type\":\"DECIDED\",\"owner\":\"client\",\"reference\":\"ref\",\"status\":\"ACCEPTED\"}";
        when(repo.existsById("event-1")).thenReturn(false,true);
        consumer.consume(event); consumer.consume(event);
        verify(repo,times(1)).save(any());
    }
    @Test void creationDoesNotNotify() throws Exception {
        var repo=mock(NotificationRepository.class);
        new NotificationConsumer(repo,new ObjectMapper()).consume("{\"type\":\"CREATED\"}");
        verifyNoInteractions(repo);
    }
}
