package org.traccar.sms;

import org.junit.jupiter.api.Test;
import org.traccar.config.Config;
import org.traccar.config.Keys;

import jakarta.ws.rs.client.AsyncInvoker;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.client.InvocationCallback;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.Response;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class HttpSmsClientTest {

    @Test
    public void testGet() throws Exception {
        Config config = new Config();
        config.setString(Keys.SMS_HTTP_URL, "https://example.test/sms?to={phone}&text={message}");

        Client client = mock(Client.class);
        WebTarget target = mock(WebTarget.class);
        Invocation.Builder builder = mock(Invocation.Builder.class);
        AsyncInvoker invoker = mock(AsyncInvoker.class);
        Response response = mock(Response.class);
        when(client.target("https://example.test/sms?to=%2B49123&text=A+%26+B")).thenReturn(target);
        when(target.request()).thenReturn(builder);
        when(builder.async()).thenReturn(invoker);
        when(response.getStatus()).thenReturn(200);
        doAnswer(call -> {
            InvocationCallback<Response> callback = call.getArgument(0);
            callback.completed(response);
            return null;
        }).when(invoker).get(any(InvocationCallback.class));

        new HttpSmsClient(config, client).sendMessage("+49123", "A & B", false).get(5, TimeUnit.SECONDS);

        verify(response).close();
    }

    @Test
    public void testPost() throws Exception {
        Config config = new Config();
        config.setString(Keys.SMS_HTTP_URL, "https://example.test/sms");
        config.setString(Keys.SMS_HTTP_TEMPLATE, "to={phone}&text={message}");

        Client client = mock(Client.class);
        WebTarget target = mock(WebTarget.class);
        Invocation.Builder builder = mock(Invocation.Builder.class);
        AsyncInvoker invoker = mock(AsyncInvoker.class);
        Response response = mock(Response.class);
        when(client.target("https://example.test/sms")).thenReturn(target);
        when(target.request()).thenReturn(builder);
        when(builder.async()).thenReturn(invoker);
        when(response.getStatus()).thenReturn(200);
        doAnswer(call -> {
            Entity<?> entity = call.getArgument(0);
            assertEquals("to=%2B49123&text=A+%26+B", entity.getEntity());
            InvocationCallback<Response> callback = call.getArgument(1);
            callback.completed(response);
            return null;
        }).when(invoker).post(any(Entity.class), any(InvocationCallback.class));

        new HttpSmsClient(config, client).sendMessage("+49123", "A & B", false).get(5, TimeUnit.SECONDS);

        verify(response).close();
    }

}
