package ru.job4j.dream.servlet;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.job4j.dream.store.MemStore;
import ru.job4j.dream.store.PsqlStore;
import ru.job4j.dream.store.Store;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CandidateServletTest {
    @Test
    public void whenNewCandidate() throws IOException {
        Store store = MemStore.instOf();
        try (MockedStatic<PsqlStore> psqlStore = Mockito.mockStatic(PsqlStore.class)) {
            psqlStore.when(PsqlStore::instOf).thenReturn(store);
            HttpServletRequest req = mock(HttpServletRequest.class);
            HttpServletResponse resp = mock(HttpServletResponse.class);
            when(req.getParameter("id")).thenReturn("1");
            when(req.getParameter("name")).thenReturn("Иван Петров");
            when(req.getParameter("city")).thenReturn("1");
            when(req.getParameter("photoId")).thenReturn("1");
            new CandidateServlet().doPost(req, resp);
            assertEquals(store.findAllCandidates().iterator().next().getName(), "Иван Петров");
        }
    }
}
