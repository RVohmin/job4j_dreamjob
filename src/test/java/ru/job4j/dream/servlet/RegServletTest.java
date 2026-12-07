package ru.job4j.dream.servlet;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.job4j.dream.model.User;
import ru.job4j.dream.store.MemStore;
import ru.job4j.dream.store.PsqlStore;
import ru.job4j.dream.store.Store;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class RegServletTest {
    @Test
    public void whenNewReg() throws IOException {
        Store store = MemStore.instOf();
        try (MockedStatic<PsqlStore> psqlStore = Mockito.mockStatic(PsqlStore.class)) {
            psqlStore.when(PsqlStore::instOf).thenReturn(store);
            HttpServletRequest req = mock(HttpServletRequest.class);
            HttpServletResponse resp = mock(HttpServletResponse.class);
            HttpSession sc = mock(HttpSession.class);
            when(req.getSession()).thenReturn(sc);
            when(req.getParameter("login")).thenReturn("Alex");
            when(req.getParameter("email")).thenReturn("root@root.com");
            when(req.getParameter("password")).thenReturn("root");
            User user = new User(1, "Alex", "root@root.com", "root");

            new RegServlet().doPost(req, resp);
            assertEquals(store.findAllUser().iterator().next(), user);
        }
    }
}
